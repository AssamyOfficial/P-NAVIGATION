package corp.prime.navigation;

import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Locale;

public final class NavigationCommand implements CommandExecutor, TabCompleter {
    private final PNavigationPlugin plugin;

    public NavigationCommand(PNavigationPlugin plugin) {
        this.plugin = plugin;
    }

    private void message(CommandSender sender, String body) {
        String prefix = plugin.getConfig().getString("messages.prefix",
                "<#75DFFF><bold>NAVI</bold></#75DFFF> <dark_gray>»</dark_gray>");
        sender.sendMessage(plugin.getMiniMessage().deserialize(prefix + " " + body));
    }

    private void homeMessage(CommandSender sender, String key, String name) {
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
        message(sender, body);
    }

    private void warpMessage(CommandSender sender, String key, String name) {
        String body = switch (key) {
            case "set" -> "<green>✦ Варп <white>" + name + "</white> создан или обновлён.";
            case "delete" -> "<green>✦ Варп <white>" + name + "</white> удалён.";
            case "teleport" -> "<green>⌖ Телепортация на варп <white>" + name + "</white> выполнена.";
            case "empty" -> "<yellow>На сервере пока нет варпов. Администратор может создать его командой <white>/setwarp</white>.";
            case "list" -> "<aqua>✦ Доступные варпы: <white>" + name + "</white>";
            case "invalid" -> "<red>Некорректное имя. Используйте 1–32 символа: латиница, цифры, _ или -.";
            case "not-found" -> "<red>Варп не найден.";
            case "unsafe" -> "<red>Точка варпа небезопасна. Телепортация отменена.";
            case "world" -> "<red>Мир, в котором находился варп, недоступен.";
            case "no-permission" -> "<red>Недостаточно прав.";
            default -> "<red>Не удалось выполнить операцию с варпом. Подробности в консоли.";
        };
        message(sender, body);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String cmd = command.getName().toLowerCase(Locale.ROOT);

        if (cmd.equals("pnav")) {
            if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
                message(sender, "<#75DFFF><bold>PRIME NAVIGATION</bold> <gray>• NAVI");
                message(sender, "<aqua>/sethome [имя] <dark_gray>— <gray>сохранить дом");
                message(sender, "<aqua>/home [имя] <dark_gray>— <gray>телепортироваться домой");
                message(sender, "<aqua>/homes <dark_gray>— <gray>список домов");
                message(sender, "<aqua>/delhome <имя> <dark_gray>— <gray>удалить дом");
                message(sender, "<aqua>/setwarp <имя> <dark_gray>— <gray>создать или обновить варп");
                message(sender, "<aqua>/warp <имя> <dark_gray>— <gray>телепортироваться на варп");
                message(sender, "<aqua>/warps <dark_gray>— <gray>список варпов");
                message(sender, "<aqua>/delwarp <имя> <dark_gray>— <gray>удалить варп");
                message(sender, "<dark_gray>Полное название: PRIME Navigation. Краткое название: NAVI.");
                return true;
            }
            if (args.length == 1 && args[0].equalsIgnoreCase("version")) {
                message(sender, "<gray>Версия: <white>" + plugin.getDescription().getVersion());
                return true;
            }
            message(sender, "<yellow>Использование: <white>/pnav [help|version]");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Эту команду может выполнить только игрок.");
            return true;
        }

        switch (cmd) {
            case "sethome" -> {
                if (!player.hasPermission("prime.navigation.home.set")) { homeMessage(player, "no-permission", ""); return true; }
                if (args.length > 1) { homeMessage(player, "invalid", ""); return true; }
                String name = args.length == 0 ? "home" : args[0];
                handleHome(player, plugin.homeManager().set(player, name), "set", name);
            }
            case "home" -> {
                if (!player.hasPermission("prime.navigation.home.teleport")) { homeMessage(player, "no-permission", ""); return true; }
                if (args.length == 0) {
                    List<String> homes = plugin.homeManager().list(player);
                    if (homes.size() == 1) handleHome(player, plugin.homeManager().teleport(player, homes.get(0)), "teleport", "");
                    else if (homes.isEmpty()) homeMessage(player, "empty", "");
                    else homeMessage(player, "list", String.join(", ", homes));
                } else if (args.length == 1) handleHome(player, plugin.homeManager().teleport(player, args[0]), "teleport", "");
                else homeMessage(player, "invalid", "");
            }
            case "delhome" -> {
                if (!player.hasPermission("prime.navigation.home.delete")) { homeMessage(player, "no-permission", ""); return true; }
                if (args.length != 1) { homeMessage(player, "invalid", ""); return true; }
                handleHome(player, plugin.homeManager().delete(player, args[0]), "delete", args[0]);
            }
            case "homes" -> {
                if (!player.hasPermission("prime.navigation.home.list")) { homeMessage(player, "no-permission", ""); return true; }
                List<String> homes = plugin.homeManager().list(player);
                if (homes.isEmpty()) homeMessage(player, "empty", "");
                else homeMessage(player, "list", String.join(", ", homes));
            }
            case "setwarp" -> {
                if (!player.hasPermission("prime.navigation.warp.set")) { warpMessage(player, "no-permission", ""); return true; }
                if (args.length != 1) { warpMessage(player, "invalid", ""); return true; }
                handleWarp(player, plugin.warpManager().set(player, args[0]), "set", args[0]);
            }
            case "warp" -> {
                if (!player.hasPermission("prime.navigation.warp.teleport")) { warpMessage(player, "no-permission", ""); return true; }
                if (args.length == 0) {
                    List<String> warps = plugin.warpManager().list();
                    if (warps.isEmpty()) warpMessage(player, "empty", "");
                    else warpMessage(player, "list", String.join(", ", warps));
                } else if (args.length == 1) handleWarp(player, plugin.warpManager().teleport(player, args[0]), "teleport", args[0]);
                else warpMessage(player, "invalid", "");
            }
            case "warps" -> {
                if (!player.hasPermission("prime.navigation.warp.list")) { warpMessage(player, "no-permission", ""); return true; }
                List<String> warps = plugin.warpManager().list();
                if (warps.isEmpty()) warpMessage(player, "empty", "");
                else warpMessage(player, "list", String.join(", ", warps));
            }
            case "delwarp" -> {
                if (!player.hasPermission("prime.navigation.warp.delete")) { warpMessage(player, "no-permission", ""); return true; }
                if (args.length != 1) { warpMessage(player, "invalid", ""); return true; }
                handleWarp(player, plugin.warpManager().delete(args[0]), "delete", args[0]);
            }
            default -> { return false; }
        }
        return true;
    }

    private void handleHome(Player player, HomeManager.Result result, String success, String name) {
        switch (result) {
            case SUCCESS -> homeMessage(player, success, name);
            case INVALID -> homeMessage(player, "invalid", "");
            case LIMIT -> homeMessage(player, "limit", "");
            case NOT_FOUND -> homeMessage(player, "not-found", "");
            case WORLD -> homeMessage(player, "world", "");
            case UNSAFE -> homeMessage(player, "unsafe", "");
            case ERROR -> homeMessage(player, "error", "");
        }
    }

    private void handleWarp(Player player, WarpManager.Result result, String success, String name) {
        switch (result) {
            case SUCCESS -> warpMessage(player, success, name);
            case INVALID -> warpMessage(player, "invalid", "");
            case NOT_FOUND -> warpMessage(player, "not-found", "");
            case WORLD -> warpMessage(player, "world", "");
            case UNSAFE -> warpMessage(player, "unsafe", "");
            case ERROR -> warpMessage(player, "error", "");
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String cmd = command.getName().toLowerCase(Locale.ROOT);
        String prefix = args[0].toLowerCase(Locale.ROOT);
        if (cmd.equals("pnav")) return List.of("help", "version").stream().filter(s -> s.startsWith(prefix)).toList();
        if (!(sender instanceof Player player)) return List.of();
        if (cmd.equals("sethome") && player.hasPermission("prime.navigation.home.set")) {
            return plugin.homeManager().list(player).stream().filter(s -> s.startsWith(prefix)).toList();
        }
        if ((cmd.equals("home") && player.hasPermission("prime.navigation.home.teleport"))
                || (cmd.equals("delhome") && player.hasPermission("prime.navigation.home.delete"))) {
            return plugin.homeManager().list(player).stream().filter(s -> s.startsWith(prefix)).toList();
        }
        if (cmd.equals("setwarp") && player.hasPermission("prime.navigation.warp.set")) {
            return plugin.warpManager().list().stream().filter(s -> s.startsWith(prefix)).toList();
        }
        if ((cmd.equals("warp") && player.hasPermission("prime.navigation.warp.teleport"))
                || (cmd.equals("delwarp") && player.hasPermission("prime.navigation.warp.delete"))) {
            return plugin.warpManager().list().stream().filter(s -> s.startsWith(prefix)).toList();
        }
        return List.of();
    }
}
