package id.lintang.rpg;

import id.lintang.rpg.core.gui.ClassSelectionGui;
import id.lintang.rpg.core.player.PlayerProfile;
import id.lintang.rpg.core.player.PlayerProfileService;
import java.util.logging.Level;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

final class PlayerLifecycleListener implements Listener {
    private final LintangRPGPlugin plugin;private final PlayerProfileService profiles;private final ClassSelectionGui classGui;
    PlayerLifecycleListener(LintangRPGPlugin plugin,PlayerProfileService profiles,ClassSelectionGui classGui){this.plugin=plugin;this.profiles=profiles;this.classGui=classGui;}
    @EventHandler public void onJoin(PlayerJoinEvent event){var player=event.getPlayer();var uuid=player.getUniqueId();var name=player.getName();plugin.getServer().getScheduler().runTaskAsynchronously(plugin,()->{PlayerProfile profile;try{profile=profiles.loadOrCreate(uuid,name);}catch(Exception e){plugin.getLogger().log(Level.SEVERE,"Failed loading profile for "+uuid,e);return;}PlayerProfile result=profile;plugin.getServer().getScheduler().runTask(plugin,()->{if(!player.isOnline())return;if(result.classId()==null){player.sendMessage("§6Choose your permanent LintangRPG class.");classGui.open(player);}});});}
}
