package id.lintang.rpg;

import id.lintang.rpg.core.character.ClassService;
import id.lintang.rpg.core.character.CharacterService;
import id.lintang.rpg.core.character.EvolutionService;
import id.lintang.rpg.core.character.RankService;
import id.lintang.rpg.core.command.LintangCommand;
import id.lintang.rpg.core.config.MessageService;
import id.lintang.rpg.core.database.DatabaseManager;
import id.lintang.rpg.core.database.PlayerRepository;
import id.lintang.rpg.core.database.ProgressRepository;
import id.lintang.rpg.core.gui.ClassSelectionGui;
import id.lintang.rpg.core.player.PlayerProfileService;
import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class LintangRPGPlugin extends JavaPlugin {
    private DatabaseManager database; private PlayerRepository playerRepository; private PlayerProfileService profiles; private MessageService messages; private ClassService classes; private CharacterService characters; private EvolutionService evolutions; private RankService ranks; private ClassSelectionGui classGui;
    @Override public void onEnable(){saveDefaultConfig();saveResource("messages.yml",false);this.messages=new MessageService(this);try{database=new DatabaseManager(this);database.initialize();playerRepository=new PlayerRepository(database);profiles=new PlayerProfileService(playerRepository);classes=new ClassService(this);characters=new CharacterService(this,playerRepository,classes);evolutions=new EvolutionService(this,playerRepository,classes);ranks=new RankService(this,playerRepository,new ProgressRepository(database));classGui=new ClassSelectionGui(classes);getServer().getPluginManager().registerEvents(classGui,this);getServer().getPluginManager().registerEvents(new PlayerLifecycleListener(this,profiles,classGui),this);}catch(SQLException e){getLogger().log(Level.SEVERE,"Could not initialize LintangRPG",e);getServer().getPluginManager().disablePlugin(this);return;}LintangCommand executor=new LintangCommand(this,profiles,messages,classes,characters,evolutions);PluginCommand command=Objects.requireNonNull(getCommand("lintangrpg"));command.setExecutor(executor);command.setTabCompleter(executor);getLogger().info("LintangRPG foundation and character services enabled.");}
    @Override public void onDisable(){if(database!=null)database.close();}
    public void reloadMessages(){reloadConfig();messages.reload();classes.reload();}
}
