package id.lintang.rpg.core.character;

import id.lintang.rpg.LintangRPGPlugin;
import id.lintang.rpg.core.database.PlayerRepository;
import id.lintang.rpg.core.player.PlayerProfile;
import java.sql.SQLException;
import java.util.UUID;

public final class CharacterService {
    private final LintangRPGPlugin plugin;
    private final PlayerRepository repository;
    private final ClassService classes;
    public CharacterService(LintangRPGPlugin plugin, PlayerRepository repository, ClassService classes) { this.plugin=plugin; this.repository=repository; this.classes=classes; }
    public void chooseClass(UUID player, String id) throws SQLException {
        if (classes.find(id).isEmpty()) throw new IllegalArgumentException("Unknown class: " + id);
        repository.chooseClass(player, id.toLowerCase(java.util.Locale.ROOT));
    }
    public PlayerProfile grantExperience(UUID player, long amount) throws SQLException {
        int cap=Math.max(1, plugin.getConfig().getInt("character.level-cap",100));
        int points=Math.max(0, plugin.getConfig().getInt("character.stat-points-per-level",5));
        double base=plugin.getConfig().getDouble("character.exp-base",100.0);
        double exponent=plugin.getConfig().getDouble("character.exp-exponent",1.6);
        return repository.addExperience(player, amount, cap, points, level -> {
            double raw=base*Math.pow(level,exponent);
            return raw >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.max(1L, (long)Math.ceil(raw));
        });
    }
    public PlayerProfile allocate(UUID player, String stat, int amount) throws SQLException { return repository.allocateStat(player, stat, amount); }
}
