package id.lintang.rpg.core.character;

import id.lintang.rpg.LintangRPGPlugin;
import id.lintang.rpg.core.database.PlayerRepository;
import id.lintang.rpg.core.database.ProgressRepository;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public final class RankService {
    private static final List<String> ORDER=List.of("E","D","C","B","A","S","SS","SSS","EX");
    private final LintangRPGPlugin plugin;private final PlayerRepository players;private final ProgressRepository progress;
    public RankService(LintangRPGPlugin plugin,PlayerRepository players,ProgressRepository progress){this.plugin=plugin;this.players=players;this.progress=progress;}
    public void addProgress(UUID player,String category,long amount)throws SQLException {if(amount<=0)return;String key=category.toLowerCase(java.util.Locale.ROOT);if(!List.of("ore_mining","gathering","monster_kills","boss_kills","dungeon_completions").contains(key))throw new IllegalArgumentException("Unsupported rank progress category");progress.addRankProgress(player,key,amount);checkPromotion(player);}
    public boolean checkPromotion(UUID player)throws SQLException {var p=players.find(player).orElseThrow(()->new SQLException("Profile not found"));int i=ORDER.indexOf(p.rankId().toUpperCase(java.util.Locale.ROOT));if(i<0||i>=ORDER.size()-1)return false;String next=ORDER.get(i+1);var req=plugin.getConfig().getConfigurationSection("rank.requirements."+next);if(req==null||p.level()<req.getInt("level",0))return false;for(String c:List.of("ore_mining","gathering","monster_kills","boss_kills","dungeon_completions"))if(progress.rankProgress(player,c)<req.getLong(c,0))return false;players.setRank(player,next);return true;}
}
