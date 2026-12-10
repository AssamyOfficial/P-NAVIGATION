package corp.prime.navigation;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main lifecycle entry point for P-NAVIGATION.
 *
 * <p>Navigation features are implemented in dedicated components. This class
 * owns their lifecycle and keeps startup/shutdown predictable.</p>
 */
public final class PNavigationPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("P-NAVIGATION enabled. Standalone mode is available.");
    }

    @Override
    public void onDisable() {
        getLogger().info("P-NAVIGATION disabled.");
    }
}
