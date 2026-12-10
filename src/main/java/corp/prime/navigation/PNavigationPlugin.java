package corp.prime.navigation;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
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
        registerPrimeApiProvider();
        getLogger().info("PRIME Navigation (NAVI) " + getDescription().getVersion()
                + " enabled. Homes and warps modules ready.");
    }

    @Override
    public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        getLogger().info("NAVI disabled.");
    }

    public HomeManager homeManager() { return homeManager; }
    public WarpManager warpManager() { return warpManager; }

    private void registerPrimeApiProvider() {
        var primeApi = getServer().getPluginManager().getPlugin("PrimeAPI");
        if (primeApi == null || !primeApi.isEnabled()) {
            getLogger().info("PrimeAPI not found; NAVI is running in standalone mode.");
            return;
        }

        try {
            ClassLoader apiLoader = primeApi.getClass().getClassLoader();
            Class<?> serviceType = Class.forName(
                    "corp.prime.api.navigation.NavigationService", true, apiLoader);
            Class<?> providerType = Class.forName(
                    "corp.prime.navigation.PrimeApiNavigationProvider", true, getClass().getClassLoader());
            Object provider = providerType.getConstructor(PNavigationPlugin.class).newInstance(this);
            Method register = org.bukkit.plugin.ServicesManager.class.getMethod(
                    "register", Class.class, Object.class,
                    org.bukkit.plugin.Plugin.class, ServicePriority.class);
            register.invoke(getServer().getServicesManager(), serviceType, provider, this, ServicePriority.Normal);
            getLogger().info("PrimeAPI NavigationService registered (provider: P-NAVIGATION).");
        } catch (ReflectiveOperationException | LinkageError exception) {
            getLogger().severe("Could not register PrimeAPI NavigationService: " + exception.getMessage());
            getLogger().warning("NAVI remains available through its standalone commands.");
        }
    }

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
