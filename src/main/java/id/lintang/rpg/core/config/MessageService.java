package id.lintang.rpg.core.config;

import id.lintang.rpg.LintangRPGPlugin;
import java.io.File;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.YamlConfiguration;

public final class MessageService {
    private final LintangRPGPlugin plugin;
    private YamlConfiguration messages;
    public MessageService(LintangRPGPlugin plugin) { this.plugin = plugin; reload(); }
    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) plugin.saveResource("messages.yml", false);
        messages = YamlConfiguration.loadConfiguration(file);
    }
    public String get(String path) { return color(messages.getString(path, "Missing message: " + path)); }
    public String format(String path, String... values) {
        String message = get(path);
        for (int i = 0; i + 1 < values.length; i += 2) message = message.replace("{" + values[i] + "}", values[i + 1]);
        return color(messages.getString("prefix", "") + message);
    }
    private String color(String text) { return ChatColor.translateAlternateColorCodes('&', text); }
}
