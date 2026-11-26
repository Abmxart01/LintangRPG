package id.lintang.rpg.core.character;

import id.lintang.rpg.core.database.PlayerRepository;
import java.sql.SQLException;
import java.util.UUID;

public final class CharacterService {
    private final id.lintang.rpg.LintangRPGPlugin plugin;private final PlayerRepository repository;private final ClassService classes;
    public CharacterService(id.lintang.rpg.LintangRPGPlugin plugin,PlayerRepository repository,ClassService classes){this.plugin=plugin;this.repository=repository;this.classes=classes;}
    public void chooseClass(UUID player,String id)throws SQLException {if(classes.find(id).isEmpty())throw new IllegalArgumentException("Unknown class: "+id);repository.chooseClass(player,id.toLowerCase(java.util.Locale.ROOT));}
    public id.lintang.rpg.core.player.PlayerProfile grantExperience(UUID player,long amount)throws SQLException {int cap=Math.max(1,plugin.getConfig().getInt("character.level-cap",100)),points=Math.max(0,plugin.getConfig().getInt("character.stat-points-per-level",5));double base=plugin.getConfig().getDouble("character.exp-base",100),exponent=plugin.getConfig().getDouble("character.exp-exponent",1.6);return repository.addExperience(player,amount,cap,points,l->Math.max(1,(long)Math.ceil(base*Math.pow(l,exponent))));}
    public id.lintang.rpg.core.player.PlayerProfile allocate(UUID player,String stat,int amount)throws SQLException{return repository.allocateStat(player,stat,amount);}
}
