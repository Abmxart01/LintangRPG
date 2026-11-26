package id.lintang.rpg.core.command;

import id.lintang.rpg.LintangRPGPlugin;
import id.lintang.rpg.core.config.MessageService;
import id.lintang.rpg.core.player.PlayerProfile;
import id.lintang.rpg.core.player.PlayerProfileService;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class LintangCommand implements CommandExecutor, TabCompleter {
    private final LintangRPGPlugin plugin;
    private final PlayerProfileService profiles;
    private final MessageService messages;
    public LintangCommand(LintangRPGPlugin plugin, PlayerProfileService profiles, MessageService messages) { this.plugin = plugin; this.profiles = profiles; this.messages = messages; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage("§6LintangRPG §7| /lrpg profile [player], /lrpg reload"); return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                if (!sender.hasPermission("lintangrpg.admin")) { sender.sendMessage(messages.get("command.no-permission")); return true; }
                plugin.reloadMessages(); sender.sendMessage(messages.get("success.reloaded")); return true;
            }
            case "profile" -> {
                Player target;
                if (args.length > 1) {
                    if (!sender.hasPermission("lintangrpg.admin")) { sender.sendMessage(messages.get("command.no-permission")); return true; }
                    target = Bukkit.getPlayerExact(args[1]);
                } else target = sender instanceof Player player ? player : null;
                if (target == null) { sender.sendMessage(sender instanceof Player ? messages.get("error.player-not-found") : messages.get("command.player-only")); return true; }
                try {
                    PlayerProfile profile = profiles.find(target.getUniqueId());
                    if (profile == null) { sender.sendMessage(messages.get("error.player-not-found")); return true; }
                    sender.sendMessage(messages.format("success.profile", "player", profile.lastName(), "level", String.valueOf(profile.level()), "exp", String.valueOf(profile.exp()), "class", profile.classId() == null ? "Belum dipilih" : profile.classId(), "rank", profile.rankId()));
                } catch (SQLException exception) { sender.sendMessage(messages.get("error.database")); plugin.getLogger().severe(exception.getMessage()); }
                return true;
            }
            case "admin" -> {
                if (!sender.hasPermission("lintangrpg.admin")) { sender.sendMessage(messages.get("command.no-permission")); return true; }
                sender.sendMessage(messages.get("admin.usage")); return true;
            }
            default -> { sender.sendMessage(messages.get("command.unknown")); return true; }
        }
    }

    @Override public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("help", "profile", "reload", "admin").stream().filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        if (args.length == 2 && args[0].equalsIgnoreCase("profile") && sender.hasPermission("lintangrpg.admin")) return Bukkit.getOnlinePlayers().stream().map(Player::getName).filter(n -> n.toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        return List.of();
    }
}
