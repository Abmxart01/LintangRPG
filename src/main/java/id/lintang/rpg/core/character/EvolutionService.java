package id.lintang.rpg.core.character;

import id.lintang.rpg.LintangRPGPlugin;
import id.lintang.rpg.core.database.PlayerRepository;
import java.sql.SQLException;
import java.util.UUID;

/** Quest completion is recorded by the quest module; evolution verifies persisted quest IDs before changing stage. */
public final class EvolutionService {
    private final LintangRPGPlugin plugin; private final PlayerRepository repository; private final ClassService classes;
    public EvolutionService(LintangRPGPlugin plugin,PlayerRepository repository,ClassService classes){this.plugin=plugin;this.repository=repository;this.classes=classes;}
    public void completeQuest(UUID player,String questId)throws SQLException { if(questId==null||questId.isBlank())throw new IllegalArgumentException("Quest id required");repository.completeQuest(player,questId);tryEvolve(player); }
    public boolean tryEvolve(UUID player)throws SQLException {
        var profile=repository.find(player).orElseThrow(()->new SQLException("Profile not found")); if(profile.classId()==null)return false;
        var def=classes.find(profile.classId()).orElseThrow(()->new SQLException("Unknown class in profile"));
        int next=profile.evolution()+1; if(next>2)return false;
        String quest=plugin.getConfig().getString("evolution.quests."+profile.classId()+"."+next,"");if(quest.isBlank()||!repository.hasQuest(player,quest))return false;
        repository.setEvolution(player,next);return true;
    }
    public void adminGrant(UUID player,int stage)throws SQLException {if(stage<1||stage>2)throw new IllegalArgumentException("Stage must be 1 or 2");var profile=repository.find(player).orElseThrow(()->new SQLException("Profile not found"));if(profile.classId()==null)throw new IllegalArgumentException("Player must select a class first");classes.find(profile.classId()).orElseThrow(()->new IllegalArgumentException("Unknown player class"));if(stage!=profile.evolution()+1)throw new IllegalArgumentException("Evolution stages must be granted in order");repository.setEvolution(player,stage);}
}
