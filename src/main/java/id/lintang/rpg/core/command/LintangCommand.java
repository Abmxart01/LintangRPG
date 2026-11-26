package id.lintang.rpg.core.command;

import id.lintang.rpg.LintangRPGPlugin;
import id.lintang.rpg.core.character.CharacterService;
import id.lintang.rpg.core.character.ClassService;
import id.lintang.rpg.core.character.EvolutionService;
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

public final class LintangCommand implements CommandExecutor,TabCompleter {
    private final LintangRPGPlugin plugin;private final PlayerProfileService profiles;private final MessageService messages;private final ClassService classes;private final CharacterService characters;private final EvolutionService evolutions;
    public LintangCommand(LintangRPGPlugin plugin,PlayerProfileService profiles,MessageService messages,ClassService classes,CharacterService characters,EvolutionService evolutions){this.plugin=plugin;this.profiles=profiles;this.messages=messages;this.classes=classes;this.characters=characters;this.evolutions=evolutions;}
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args){if(args.length==0||args[0].equalsIgnoreCase("help")){sender.sendMessage("§6LintangRPG §7| /lrpg profile | /lrpg class choose <class> | /lrpg stats add <stat> <points> | /lrpg reload");return true;}try{return switch(args[0].toLowerCase(Locale.ROOT)){
        case "reload"->{if(!admin(sender))yield true;plugin.reloadMessages();sender.sendMessage(messages.get("success.reloaded"));yield true;}
        case "profile"->{Player p=sender instanceof Player x?x:null;if(p==null){sender.sendMessage(messages.get("command.player-only"));yield true;}PlayerProfile data=profiles.find(p.getUniqueId());if(data==null){sender.sendMessage(messages.get("error.player-not-found"));yield true;}sender.sendMessage(messages.format("success.profile","player",data.lastName(),"level",String.valueOf(data.level()),"exp",String.valueOf(data.exp()),"class",data.classId()==null?"Unchosen":data.classId(),"rank",data.rankId()));yield true;}
        case "class"->{if(args.length==3&&args[1].equalsIgnoreCase("choose")&&sender instanceof Player p){characters.chooseClass(p.getUniqueId(),args[2]);sender.sendMessage("§aClass permanently selected: §f"+args[2]);yield true;}sender.sendMessage("§e/lrpg class choose <class>");yield true;}
        case "stats"->{if(args.length==4&&args[1].equalsIgnoreCase("add")&&sender instanceof Player p){int amount=Integer.parseInt(args[3]);var updated=characters.allocate(p.getUniqueId(),args[2],amount);sender.sendMessage("§aAllocated "+amount+" points to "+args[2]+". Remaining: "+updated.statPoints());yield true;}sender.sendMessage("§e/lrpg stats add <str|vit|agi|int|per> <points>");yield true;}
        case "admin"->{if(!admin(sender))yield true;if(args.length>=2&&args[1].equalsIgnoreCase("evolution")&&args.length==4){Player target=Bukkit.getPlayerExact(args[2]);if(target==null){sender.sendMessage(messages.get("error.player-not-found"));yield true;}int stage=Integer.parseInt(args[3]);evolutions.adminGrant(target.getUniqueId(),stage);sender.sendMessage("§aEvolution granted.");target.sendMessage("§dYour class evolution advanced to stage "+stage+".");yield true;}if(args.length>=2&&args[1].equalsIgnoreCase("quest-complete")&&args.length==4){Player target=Bukkit.getPlayerExact(args[2]);if(target==null){sender.sendMessage(messages.get("error.player-not-found"));yield true;}evolutions.completeQuest(target.getUniqueId(),args[3]);sender.sendMessage("§aQuest completion recorded; evolution requirements checked.");yield true;}sender.sendMessage("§e/lrpg admin <evolution|quest-complete> <player> <stage|quest-id>");yield true;}
        default->{sender.sendMessage(messages.get("command.unknown"));yield true;}};}catch(NumberFormatException e){sender.sendMessage("§cExpected a valid number.");return true;}catch(IllegalArgumentException|SQLException e){sender.sendMessage("§c"+e.getMessage());plugin.getLogger().fine("Command rejected: "+e.getMessage());return true;}}
    private boolean admin(CommandSender sender){if(sender.hasPermission("lintangrpg.admin"))return true;sender.sendMessage(messages.get("command.no-permission"));return false;}
    @Override public List<String> onTabComplete(CommandSender sender,Command command,String alias,String[] args){if(args.length==1)return List.of("help","profile","class","stats","reload","admin").stream().filter(x->x.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();if(args.length==2&&args[0].equalsIgnoreCase("class"))return List.of("choose");if(args.length==3&&args[0].equalsIgnoreCase("class")&&args[1].equalsIgnoreCase("choose"))return classes.all().stream().map(x->x.id()).toList();if(args.length==2&&args[0].equalsIgnoreCase("stats"))return List.of("add");if(args.length==3&&args[0].equalsIgnoreCase("stats")&&args[1].equalsIgnoreCase("add"))return List.of("str","vit","agi","int","per");if(args.length==2&&args[0].equalsIgnoreCase("admin")&&sender.hasPermission("lintangrpg.admin"))return List.of("evolution","quest-complete");if(args.length==3&&args[0].equalsIgnoreCase("admin"))return Bukkit.getOnlinePlayers().stream().map(Player::getName).toList();return List.of();}
}
