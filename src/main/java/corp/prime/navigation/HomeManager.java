package corp.prime.navigation;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public final class HomeManager {
    private final PNavigationPlugin plugin;
    private final File file;
    private final YamlConfiguration data;

    public HomeManager(PNavigationPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "homes.yml");
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            throw new IllegalStateException("Could not create P-NAVIGATION data folder");
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public Result set(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        String base = player.getUniqueId().toString();
        ConfigurationSection section = data.getConfigurationSection(base);
        boolean exists = section != null && section.contains(name);
        int max = Math.max(1, plugin.getConfig().getInt("homes.max-per-player", 3));
        int count = section == null ? 0 : section.getKeys(false).size();
        if (!exists && count >= max && !player.hasPermission("prime.navigation.home.bypass.limit")) {
            return Result.LIMIT;
        }
        Location location = player.getLocation();
        String path = base + "." + name;
        data.set(path + ".world", location.getWorld().getName());
        data.set(path + ".x", location.getX());
        data.set(path + ".y", location.getY());
        data.set(path + ".z", location.getZ());
        data.set(path + ".yaw", location.getYaw());
        data.set(path + ".pitch", location.getPitch());
        return save() ? Result.SUCCESS : Result.ERROR;
    }

    public Result delete(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        String path = player.getUniqueId() + "." + name;
        if (!data.contains(path)) return Result.NOT_FOUND;
        data.set(path, null);
        return save() ? Result.SUCCESS : Result.ERROR;
    }

    public Result teleport(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        Location destination = getLocation(player, name);
        if (destination == null) {
            String path = player.getUniqueId() + "." + name;
            return data.contains(path) ? Result.WORLD : Result.NOT_FOUND;
        }
        if (plugin.getConfig().getBoolean("teleport.prevent-unsafe-destinations", true)
                && !isSafe(destination)) return Result.UNSAFE;
        return player.teleport(destination) ? Result.SUCCESS : Result.ERROR;
    }

    public Location getLocation(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return null;
        String path = player.getUniqueId() + "." + name;
        if (!data.contains(path)) return null;
        World world = Bukkit.getWorld(data.getString(path + ".world", ""));
        if (world == null) return null;
        return new Location(world, data.getDouble(path + ".x"), data.getDouble(path + ".y"),
                data.getDouble(path + ".z"), (float) data.getDouble(path + ".yaw"),
                (float) data.getDouble(path + ".pitch"));
    }

    public List<String> list(Player player) {
        ConfigurationSection section = data.getConfigurationSection(player.getUniqueId().toString());
        if (section == null) return List.of();
        return section.getKeys(false).stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
    }

    private boolean isSafe(Location location) {
        int x = location.getBlockX(), y = location.getBlockY(), z = location.getBlockZ();
        if (y <= location.getWorld().getMinHeight() || y + 1 >= location.getWorld().getMaxHeight()) return false;
        var feet = location.getWorld().getBlockAt(x, y, z);
        var head = location.getWorld().getBlockAt(x, y + 1, z);
        var floor = location.getWorld().getBlockAt(x, y - 1, z);
        return feet.isPassable() && head.isPassable() && floor.getType().isSolid()
                && !feet.isLiquid() && !head.isLiquid();
    }

    private String normalize(String raw) {
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{1,16}")) return null;
        return raw.toLowerCase(Locale.ROOT);
    }

    private boolean save() {
        try { data.save(file); return true; }
        catch (IOException exception) {
            plugin.getLogger().severe("Could not save homes.yml: " + exception.getMessage());
            return false;
        }
    }

    public enum Result { SUCCESS, INVALID, LIMIT, NOT_FOUND, WORLD, UNSAFE, ERROR }
}
