package corp.prime.navigation;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class PNavigationPlugin extends JavaPlugin {
    private HomeManager homeManager;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        homeManager = new HomeManager(this);
        NavigationCommand handler = new NavigationCommand(this);
        for (String name : new String[]{"sethome", "home", "delhome", "homes"}) {
            PluginCommand command = Objects.requireNonNull(getCommand(name), "Missing command: " + name);
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        }
        getLogger().info("P-NAVIGATION " + getDescription().getVersion() + " enabled. Homes module ready.");
    }

    @Override
    public void onDisable() {
        getLogger().info("P-NAVIGATION disabled.");
    }

    public HomeManager homeManager() { return homeManager; }
    public MiniMessage getMiniMessage() { return miniMessage; }
}
