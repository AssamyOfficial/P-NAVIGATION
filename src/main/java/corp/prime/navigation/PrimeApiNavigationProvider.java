package corp.prime.navigation;

import corp.prime.api.navigation.NavigationAction;
import corp.prime.api.navigation.NavigationEntry;
import corp.prime.api.navigation.NavigationEntryType;
import corp.prime.api.navigation.NavigationResult;
import corp.prime.api.navigation.NavigationService;
import corp.prime.api.navigation.NavigationStatus;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * PrimeAPI adapter. This class is loaded only when PrimeAPI is present,
 * keeping the standalone NAVI bootstrap free from hard API class references.
 */
public final class PrimeApiNavigationProvider implements NavigationService {
    private final PNavigationPlugin plugin;

    public PrimeApiNavigationProvider(PNavigationPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getProviderId() {
        return "P-NAVIGATION";
    }

    @Override
    public NavigationResult execute(Player actor, NavigationAction action, String argument, Player target) {
        if (actor == null || action == null) {
            return NavigationResult.failure(NavigationStatus.INVALID_ARGUMENT, "navigation.invalid_argument");
        }

        return switch (action) {
            case SET_HOME -> actor.hasPermission("prime.navigation.home.set")
                    ? homeResult(plugin.homeManager().set(actor, argument), "home.set") : noPermission();
            case TELEPORT_HOME -> actor.hasPermission("prime.navigation.home.teleport")
                    ? homeResult(plugin.homeManager().teleport(actor, argument), "home.teleport") : noPermission();
            case DELETE_HOME -> actor.hasPermission("prime.navigation.home.delete")
                    ? homeResult(plugin.homeManager().delete(actor, argument), "home.delete") : noPermission();
            case SET_WARP -> actor.hasPermission("prime.navigation.warp.set")
                    ? warpResult(plugin.warpManager().set(actor, argument), "warp.set") : noPermission();
            case TELEPORT_WARP -> actor.hasPermission("prime.navigation.warp.teleport")
                    ? warpResult(plugin.warpManager().teleport(actor, argument), "warp.teleport") : noPermission();
            case DELETE_WARP -> actor.hasPermission("prime.navigation.warp.delete")
                    ? warpResult(plugin.warpManager().delete(argument), "warp.delete") : noPermission();
            default -> NavigationResult.failure(
                    NavigationStatus.PROVIDER_UNAVAILABLE, "navigation.action.unsupported");
        };
    }

    @Override
    public List<NavigationEntry> getEntries(Player viewer, NavigationEntryType type) {
        if (viewer == null || type == null) return List.of();

        List<NavigationEntry> entries = new ArrayList<>();
        if (type == NavigationEntryType.HOME) {
            if (!viewer.hasPermission("prime.navigation.home.list")) return List.of();
            for (String name : plugin.homeManager().list(viewer)) {
                Location location = plugin.homeManager().getLocation(viewer, name);
                if (location != null && location.getWorld() != null) {
                    entries.add(toEntry(NavigationEntryType.HOME, name, location));
                }
            }
        } else if (type == NavigationEntryType.WARP) {
            if (!viewer.hasPermission("prime.navigation.warp.list")) return List.of();
            for (String name : plugin.warpManager().list()) {
                Location location = plugin.warpManager().getLocation(name);
                if (location != null && location.getWorld() != null) {
                    entries.add(toEntry(NavigationEntryType.WARP, name, location));
                }
            }
        }
        return List.copyOf(entries);
    }

    private NavigationEntry toEntry(NavigationEntryType type, String name, Location location) {
        return new NavigationEntry(type, name, location.getWorld().getName(),
                location.getX(), location.getY(), location.getZ());
    }

    private NavigationResult noPermission() {
        return NavigationResult.failure(NavigationStatus.NO_PERMISSION, "navigation.no_permission");
    }

    private NavigationResult homeResult(HomeManager.Result result, String operation) {
        return switch (result) {
            case SUCCESS -> NavigationResult.success("navigation." + operation + ".success");
            case INVALID -> NavigationResult.failure(NavigationStatus.INVALID_ARGUMENT, "navigation.home.invalid");
            case LIMIT -> NavigationResult.failure(NavigationStatus.LIMIT_REACHED, "navigation.home.limit");
            case NOT_FOUND -> NavigationResult.failure(NavigationStatus.NOT_FOUND, "navigation.home.not_found");
            case WORLD -> NavigationResult.failure(NavigationStatus.WORLD_UNAVAILABLE, "navigation.home.world_unavailable");
            case UNSAFE -> NavigationResult.failure(NavigationStatus.UNSAFE_DESTINATION, "navigation.destination.unsafe");
            case ERROR -> NavigationResult.failure(NavigationStatus.INTERNAL_ERROR, "navigation.internal_error");
        };
    }

    private NavigationResult warpResult(WarpManager.Result result, String operation) {
        return switch (result) {
            case SUCCESS -> NavigationResult.success("navigation." + operation + ".success");
            case INVALID -> NavigationResult.failure(NavigationStatus.INVALID_ARGUMENT, "navigation.warp.invalid");
            case NOT_FOUND -> NavigationResult.failure(NavigationStatus.NOT_FOUND, "navigation.warp.not_found");
            case WORLD -> NavigationResult.failure(NavigationStatus.WORLD_UNAVAILABLE, "navigation.warp.world_unavailable");
            case UNSAFE -> NavigationResult.failure(NavigationStatus.UNSAFE_DESTINATION, "navigation.destination.unsafe");
            case ERROR -> NavigationResult.failure(NavigationStatus.INTERNAL_ERROR, "navigation.internal_error");
        };
    }
}
