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

public final class WarpManager {
    private final PNavigationPlugin plugin;
    private final File file;
    private final YamlConfiguration data;

    public WarpManager(PNavigationPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "warps.yml");
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            throw new IllegalStateException("Could not create PNAV data folder");
        }
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public Result set(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        Location location = player.getLocation();
        String path = name;
        data.set(path + ".world", location.getWorld().getName());
        data.set(path + ".x", location.getX());
        data.set(path + ".y", location.getY());
        data.set(path + ".z", location.getZ());
        data.set(path + ".yaw", location.getYaw());
        data.set(path + ".pitch", location.getPitch());
        data.set(path + ".created-by", player.getUniqueId().toString());
        return save() ? Result.SUCCESS : Result.ERROR;
    }

    public Result delete(String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        if (!data.contains(name)) return Result.NOT_FOUND;
        data.set(name, null);
        return save() ? Result.SUCCESS : Result.ERROR;
    }

    public Result teleport(Player player, String rawName) {
        String name = normalize(rawName);
        if (name == null) return Result.INVALID;
        if (!data.contains(name)) return Result.NOT_FOUND;
        String worldName = data.getString(name + ".world", "");
        World world = Bukkit.getWorld(worldName);
        if (world == null) return Result.WORLD;
        Location destination = new Location(world,
                data.getDouble(name + ".x"), data.getDouble(name + ".y"), data.getDouble(name + ".z"),
                (float) data.getDouble(name + ".yaw"), (float) data.getDouble(name + ".pitch"));
        if (plugin.getConfig().getBoolean("teleport.prevent-unsafe-destinations", true)
                && !isSafe(destination)) return Result.UNSAFE;
        return player.teleport(destination) ? Result.SUCCESS : Result.ERROR;
    }

    public List<String> list() {
        ConfigurationSection section = data.getConfigurationSection("");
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
        if (raw == null || !raw.matches("[A-Za-z0-9_-]{1,32}")) return null;
        return raw.toLowerCase(Locale.ROOT);
    }

    private boolean save() {
        try {
            data.save(file);
            return true;
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save warps.yml: " + exception.getMessage());
            return false;
        }
    }

    public enum Result { SUCCESS, INVALID, NOT_FOUND, WORLD, UNSAFE, ERROR }
}
