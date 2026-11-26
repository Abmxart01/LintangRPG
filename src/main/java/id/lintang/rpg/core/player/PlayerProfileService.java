package id.lintang.rpg.core.player;

import id.lintang.rpg.core.database.PlayerRepository;
import java.sql.SQLException;
import java.util.UUID;

public final class PlayerProfileService {
    private final PlayerRepository repository;
    public PlayerProfileService(PlayerRepository repository) { this.repository = repository; }
    public PlayerProfile loadOrCreate(UUID uuid, String name) throws SQLException { return repository.loadOrCreate(uuid, name); }
    public PlayerProfile find(UUID uuid) throws SQLException { return repository.find(uuid).orElse(null); }
    public void save(PlayerProfile profile) throws SQLException { repository.save(profile); }
}
