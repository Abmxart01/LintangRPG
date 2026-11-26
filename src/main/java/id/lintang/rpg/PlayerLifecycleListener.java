package id.lintang.rpg;

import id.lintang.rpg.core.player.PlayerProfileService;
import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

final class PlayerLifecycleListener implements Listener {
    private final LintangRPGPlugin plugin;
    private final PlayerProfileService profiles;

    PlayerLifecycleListener(LintangRPGPlugin plugin, PlayerProfileService profiles) {
        this.plugin = plugin;
        this.profiles = profiles;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                profiles.loadOrCreate(event.getPlayer().getUniqueId(), event.getPlayer().getName());
            } catch (Exception exception) {
                plugin.getLogger().log(Level.SEVERE, "Failed to load profile for " + event.getPlayer().getUniqueId(), exception);
                return;
            }
            // Bukkit API is touched only back on the primary server thread.
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (event.getPlayer().isOnline()) event.getPlayer().sendMessage(plugin.getName() + ": profile loaded.");
            });
        });
    }
}
