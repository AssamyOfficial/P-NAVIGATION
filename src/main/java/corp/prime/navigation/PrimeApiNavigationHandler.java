package corp.prime.navigation;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Runtime-only PrimeAPI adapter. It intentionally has no compile-time
 * references to PrimeAPI so NAVI remains buildable and loadable standalone.
 */
public final class PrimeApiNavigationHandler implements InvocationHandler {
    private final PNavigationPlugin plugin;
    private final ClassLoader apiClassLoader;

    public PrimeApiNavigationHandler(PNavigationPlugin plugin, ClassLoader apiClassLoader) {
        this.plugin = plugin;
        this.apiClassLoader = apiClassLoader;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return switch (method.getName()) {
            case "getProviderId" -> "P-NAVIGATION";
            case "execute" -> execute(args);
            case "getEntries" -> getEntries(args);
            case "toString" -> "PrimeAPI NavigationService[P-NAVIGATION]";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (args == null ? null : args[0]);
            default -> throw new UnsupportedOperationException("Unsupported NavigationService method: " + method.getName());
        };
    }

    private Object execute(Object[] args) throws Exception {
        if (args == null || args.length < 4 || !(args[0] instanceof Player actor) || args[1] == null) {
            return failure("INVALID_ARGUMENT", "navigation.invalid_argument");
        }

        String action = args[1].toString();
        String argument = (String) args[2];

        return switch (action) {
            case "SET_HOME" -> actor.hasPermission("prime.navigation.home.set")
                    ? homeResult(plugin.homeManager().set(actor, argument), "home.set") : noPermission();
            case "TELEPORT_HOME" -> actor.hasPermission("prime.navigation.home.teleport")
                    ? homeResult(plugin.homeManager().teleport(actor, argument), "home.teleport") : noPermission();
            case "DELETE_HOME" -> actor.hasPermission("prime.navigation.home.delete")
                    ? homeResult(plugin.homeManager().delete(actor, argument), "home.delete") : noPermission();
            case "SET_WARP" -> actor.hasPermission("prime.navigation.warp.set")
                    ? warpResult(plugin.warpManager().set(actor, argument), "warp.set") : noPermission();
            case "TELEPORT_WARP" -> actor.hasPermission("prime.navigation.warp.teleport")
                    ? warpResult(plugin.warpManager().teleport(actor, argument), "warp.teleport") : noPermission();
            case "DELETE_WARP" -> actor.hasPermission("prime.navigation.warp.delete")
                    ? warpResult(plugin.warpManager().delete(argument), "warp.delete") : noPermission();
            default -> failure("PROVIDER_UNAVAILABLE", "navigation.action.unsupported");
        };
    }

    private Object getEntries(Object[] args) throws Exception {
        if (args == null || args.length < 2 || !(args[0] instanceof Player viewer) || args[1] == null) {
            return List.of();
        }

        String type = args[1].toString();
        List<Object> entries = new ArrayList<>();
        if ("HOME".equals(type)) {
            if (!viewer.hasPermission("prime.navigation.home.list")) return List.of();
            for (String name : plugin.homeManager().list(viewer)) {
                Location location = plugin.homeManager().getLocation(viewer, name);
                if (location != null && location.getWorld() != null) {
                    entries.add(createEntry("HOME", name, location));
                }
            }
        } else if ("WARP".equals(type)) {
            if (!viewer.hasPermission("prime.navigation.warp.list")) return List.of();
            for (String name : plugin.warpManager().list()) {
                Location location = plugin.warpManager().getLocation(name);
                if (location != null && location.getWorld() != null) {
                    entries.add(createEntry("WARP", name, location));
                }
            }
        }
        return List.copyOf(entries);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object createEntry(String typeName, String name, Location location) throws Exception {
        Class<?> typeClass = Class.forName("corp.prime.api.navigation.NavigationEntryType", true, apiClassLoader);
        Object type = Enum.valueOf((Class<? extends Enum>) typeClass, typeName);
        Class<?> entryClass = Class.forName("corp.prime.api.navigation.NavigationEntry", true, apiClassLoader);
        Constructor<?> constructor = entryClass.getConstructor(
                typeClass, String.class, String.class,
                double.class, double.class, double.class);
        return constructor.newInstance(type, name, location.getWorld().getName(),
                location.getX(), location.getY(), location.getZ());
    }

    private Object homeResult(HomeManager.Result result, String operation) throws Exception {
        return switch (result) {
            case SUCCESS -> success("navigation." + operation + ".success");
            case INVALID -> failure("INVALID_ARGUMENT", "navigation.home.invalid");
            case LIMIT -> failure("LIMIT_REACHED", "navigation.home.limit");
            case NOT_FOUND -> failure("NOT_FOUND", "navigation.home.not_found");
            case WORLD -> failure("WORLD_UNAVAILABLE", "navigation.home.world_unavailable");
            case UNSAFE -> failure("UNSAFE_DESTINATION", "navigation.destination.unsafe");
            case ERROR -> failure("INTERNAL_ERROR", "navigation.internal_error");
        };
    }

    private Object warpResult(WarpManager.Result result, String operation) throws Exception {
        return switch (result) {
            case SUCCESS -> success("navigation." + operation + ".success");
            case INVALID -> failure("INVALID_ARGUMENT", "navigation.warp.invalid");
            case NOT_FOUND -> failure("NOT_FOUND", "navigation.warp.not_found");
            case WORLD -> failure("WORLD_UNAVAILABLE", "navigation.warp.world_unavailable");
            case UNSAFE -> failure("UNSAFE_DESTINATION", "navigation.destination.unsafe");
            case ERROR -> failure("INTERNAL_ERROR", "navigation.internal_error");
        };
    }

    private Object noPermission() throws Exception {
        return failure("NO_PERMISSION", "navigation.no_permission");
    }

    private Object success(String messageKey) throws Exception {
        Class<?> resultClass = Class.forName("corp.prime.api.navigation.NavigationResult", true, apiClassLoader);
        return resultClass.getMethod("success", String.class).invoke(null, messageKey);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object failure(String statusName, String messageKey) throws Exception {
        Class<?> statusClass = Class.forName("corp.prime.api.navigation.NavigationStatus", true, apiClassLoader);
        Object status = Enum.valueOf((Class<? extends Enum>) statusClass, statusName);
        Class<?> resultClass = Class.forName("corp.prime.api.navigation.NavigationResult", true, apiClassLoader);
        return resultClass.getMethod("failure", statusClass, String.class).invoke(null, status, messageKey);
    }
}
