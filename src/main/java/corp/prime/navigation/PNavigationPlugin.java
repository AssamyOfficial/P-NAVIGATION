package corp.prime.navigation;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class PNavigationPlugin extends JavaPlugin {
    private HomeManager homeManager;
    private WarpManager warpManager;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        registerNavigationPermissions();
        homeManager = new HomeManager(this);
        warpManager = new WarpManager(this);
        NavigationCommand handler = new NavigationCommand(this);
        for (String name : new String[]{
                "sethome", "home", "delhome", "homes",
                "setwarp", "warp", "delwarp", "warps", "pnav"
        }) {
            PluginCommand command = Objects.requireNonNull(getCommand(name), "Missing command: " + name);
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        }
        getLogger().info("PNAV " + getDescription().getVersion() + " enabled. Homes and warps modules ready.");
    }

    @Override
    public void onDisable() {
        getLogger().info("PNAV disabled.");
    }

    public HomeManager homeManager() { return homeManager; }
    public WarpManager warpManager() { return warpManager; }

    private void registerNavigationPermissions() {
        var manager = getServer().getPluginManager();
        registerPermission(manager, "prime.navigation.home.set", org.bukkit.permissions.PermissionDefault.TRUE);
        registerPermission(manager, "prime.navigation.home.teleport", org.bukkit.permissions.PermissionDefault.TRUE);
        registerPermission(manager, "prime.navigation.home.delete", org.bukkit.permissions.PermissionDefault.TRUE);
        registerPermission(manager, "prime.navigation.home.list", org.bukkit.permissions.PermissionDefault.TRUE);
        registerPermission(manager, "prime.navigation.home.bypass.limit", org.bukkit.permissions.PermissionDefault.OP);
        registerPermission(manager, "prime.navigation.warp.set", org.bukkit.permissions.PermissionDefault.OP);
        registerPermission(manager, "prime.navigation.warp.teleport", org.bukkit.permissions.PermissionDefault.TRUE);
        registerPermission(manager, "prime.navigation.warp.delete", org.bukkit.permissions.PermissionDefault.OP);
        registerPermission(manager, "prime.navigation.warp.list", org.bukkit.permissions.PermissionDefault.TRUE);
    }

    private void registerPermission(org.bukkit.plugin.PluginManager manager, String name,
                                    org.bukkit.permissions.PermissionDefault defaultValue) {
        if (manager.getPermission(name) == null) {
            manager.addPermission(new org.bukkit.permissions.Permission(name, defaultValue));
        }
    }

    public MiniMessage getMiniMessage() { return miniMessage; }
}
