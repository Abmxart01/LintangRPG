package id.lintang.rpg;

import id.lintang.rpg.core.command.LintangCommand;
import id.lintang.rpg.core.config.MessageService;
import id.lintang.rpg.core.database.DatabaseManager;
import id.lintang.rpg.core.database.PlayerRepository;
import id.lintang.rpg.core.player.PlayerProfileService;
import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/** Main entry point. Gameplay modules are wired through services, not GUI handlers. */
public final class LintangRPGPlugin extends JavaPlugin {
    private DatabaseManager database;
    private PlayerProfileService profiles;
    private MessageService messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        this.messages = new MessageService(this);
        try {
            this.database = new DatabaseManager(this);
            this.database.initialize();
            this.profiles = new PlayerProfileService(new PlayerRepository(database));
        } catch (SQLException exception) {
            getLogger().log(Level.SEVERE, "Could not initialize LintangRPG storage; disabling plugin.", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        LintangCommand executor = new LintangCommand(this, profiles, messages);
        PluginCommand command = Objects.requireNonNull(getCommand("lintangrpg"), "lintangrpg command missing from plugin.yml");
        command.setExecutor(executor);
        command.setTabCompleter(executor);
        getServer().getPluginManager().registerEvents(new PlayerLifecycleListener(this, profiles), this);
        getLogger().info("LintangRPG enabled. Optional integrations are detected independently.");
    }

    @Override
    public void onDisable() {
        if (database != null) database.close();
    }

    public void reloadMessages() {
        reloadConfig();
        messages.reload();
    }
}
