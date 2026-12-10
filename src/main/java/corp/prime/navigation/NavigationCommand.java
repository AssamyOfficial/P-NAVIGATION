package corp.prime.navigation;

import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

public final class NavigationCommand implements CommandExecutor, TabCompleter {
    private final PNavigationPlugin plugin;
    public NavigationCommand(PNavigationPlugin plugin) { this.plugin = plugin; }

    private void message(CommandSender sender, String key, String name) {
        String body = switch (key) {
            case "set" -> "<green>⌂ Дом <white>" + name + "</white> сохранён.";
            case "delete" -> "<green>⌂ Дом <white>" + name + "</white> удалён.";
            case "teleport" -> "<green>⌖ Телепортация домой выполнена.";
            case "empty" -> "<yellow>У вас пока нет сохранённых домов. Используйте <white>/sethome</white>.";
            case "list" -> "<aqua>⌂ Ваши дома: <white>" + name + "</white>";
            case "invalid" -> "<red>Некорректное имя. Используйте 1–16 символов: латиница, цифры, _ или -.";
            case "limit" -> "<red>Достигнут лимит домов.";
            case "not-found" -> "<red>Дом не найден.";
            case "unsafe" -> "<red>Точка дома небезопасна. Телепортация отменена.";
            case "world" -> "<red>Мир, в котором находился дом, недоступен.";
            case "no-permission" -> "<red>Недостаточно прав.";
            default -> "<red>Не удалось выполнить операцию с домом. Подробности в консоли.";
        };
        sender.sendMessage(plugin.getMiniMessage().deserialize(plugin.getConfig().getString("messages.prefix", "<#75DFFF><bold>P-NAVIGATION</bold></#75DFFF> <dark_gray>»</dark_gray>") + " " + body));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может выполнить только игрок.");
            return true;
        }
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        switch (cmd) {
            case "sethome" -> {
                if (!player.hasPermission("prime.navigation.home.set")) { message(player, "no-permission", ""); return true; }
                if (args.length > 1) { message(player, "invalid", ""); return true; }
                String name = args.length == 0 ? "home" : args[0];
                handle(player, plugin.homeManager().set(player, name), "set", name);
            }
            case "home" -> {
                if (!player.hasPermission("prime.navigation.home.teleport")) { message(player, "no-permission", ""); return true; }
                if (args.length == 0) {
                    List<String> homes = plugin.homeManager().list(player);
                    if (homes.size() == 1) handle(player, plugin.homeManager().teleport(player, homes.get(0)), "teleport", "");
                    else if (homes.isEmpty()) message(player, "empty", "");
                    else message(player, "list", String.join(", ", homes));
                } else if (args.length == 1) handle(player, plugin.homeManager().teleport(player, args[0]), "teleport", "");
                else message(player, "invalid", "");
            }
            case "delhome" -> {
                if (!player.hasPermission("prime.navigation.home.delete")) { message(player, "no-permission", ""); return true; }
                if (args.length != 1) { message(player, "invalid", ""); return true; }
                handle(player, plugin.homeManager().delete(player, args[0]), "delete", args[0]);
            }
            case "homes" -> {
                if (!player.hasPermission("prime.navigation.home.list")) { message(player, "no-permission", ""); return true; }
                List<String> homes = plugin.homeManager().list(player);
                if (homes.isEmpty()) message(player, "empty", "");
                else message(player, "list", String.join(", ", homes));
            }
            default -> { return false; }
        }
        return true;
    }

    private void handle(Player player, HomeManager.Result result, String success, String name) {
        switch (result) {
            case SUCCESS -> message(player, success, name);
            case INVALID -> message(player, "invalid", "");
            case LIMIT -> message(player, "limit", "");
            case NOT_FOUND -> message(player, "not-found", "");
            case WORLD -> message(player, "world", "");
            case UNSAFE -> message(player, "unsafe", "");
            case ERROR -> message(player, "error", "");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player player) || args.length != 1) return List.of();
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        if (cmd.equals("sethome")) return List.of("home").stream()
                .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        if (cmd.equals("home") || cmd.equals("delhome")) {
            return plugin.homeManager().list(player).stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        return List.of();
    }
}
