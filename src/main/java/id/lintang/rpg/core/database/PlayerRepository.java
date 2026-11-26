package id.lintang.rpg.core.database;

import id.lintang.rpg.core.player.PlayerProfile;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/** JDBC persistence for character profiles. Calls are serialized because the default SQLite backend owns one connection. */
public final class PlayerRepository {
    private final DatabaseManager database;
    public PlayerRepository(DatabaseManager database) { this.database = database; }

    public synchronized Optional<PlayerProfile> find(UUID uuid) throws SQLException {
        try (PreparedStatement statement = database.connection().prepareStatement("SELECT uuid,last_name,class_id,evolution,level,exp,rank_id,stat_points,str,vit,agi,int_stat,per FROM rpg_players WHERE uuid=?")) {
            statement.setString(1, uuid.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new PlayerProfile(UUID.fromString(rs.getString("uuid")), rs.getString("last_name"), rs.getString("class_id"), rs.getInt("evolution"), rs.getInt("level"), rs.getLong("exp"), rs.getString("rank_id"), rs.getInt("stat_points"), rs.getInt("str"), rs.getInt("vit"), rs.getInt("agi"), rs.getInt("int_stat"), rs.getInt("per")));
            }
        }
    }

    public synchronized PlayerProfile loadOrCreate(UUID uuid, String name) throws SQLException {
        Optional<PlayerProfile> existing = find(uuid);
        if (existing.isPresent()) {
            try (PreparedStatement update = database.connection().prepareStatement("UPDATE rpg_players SET last_name=?,updated_at=? WHERE uuid=?")) {
                update.setString(1, name); update.setLong(2, System.currentTimeMillis()); update.setString(3, uuid.toString()); update.executeUpdate();
            }
            PlayerProfile p = existing.get();
            return new PlayerProfile(p.uuid(), name, p.classId(), p.evolution(), p.level(), p.exp(), p.rankId(), p.statPoints(), p.str(), p.vit(), p.agi(), p.intelligence(), p.perception());
        }
        long now = System.currentTimeMillis();
        try (PreparedStatement insert = database.connection().prepareStatement("INSERT INTO rpg_players(uuid,last_name,level,rank_id,created_at,updated_at) VALUES(?,?,1,'E',?,?)")) {
            insert.setString(1, uuid.toString()); insert.setString(2, name); insert.setLong(3, now); insert.setLong(4, now); insert.executeUpdate();
        }
        return new PlayerProfile(uuid, name, null, 0, 1, 0, "E", 0, 0, 0, 0, 0, 0);
    }

    public synchronized void save(PlayerProfile p) throws SQLException {
        String sql = "UPDATE rpg_players SET last_name=?,class_id=?,evolution=?,level=?,exp=?,rank_id=?,stat_points=?,str=?,vit=?,agi=?,int_stat=?,per=?,updated_at=? WHERE uuid=?";
        try (PreparedStatement statement = database.connection().prepareStatement(sql)) {
            statement.setString(1, p.lastName()); statement.setString(2, p.classId()); statement.setInt(3, p.evolution()); statement.setInt(4, p.level()); statement.setLong(5, p.exp()); statement.setString(6, p.rankId()); statement.setInt(7, p.statPoints()); statement.setInt(8, p.str()); statement.setInt(9, p.vit()); statement.setInt(10, p.agi()); statement.setInt(11, p.intelligence()); statement.setInt(12, p.perception()); statement.setLong(13, System.currentTimeMillis()); statement.setString(14, p.uuid().toString()); statement.executeUpdate();
        }
    }

    public synchronized void chooseClass(UUID uuid, String classId) throws SQLException {
        try (PreparedStatement statement = database.connection().prepareStatement("UPDATE rpg_players SET class_id=?,updated_at=? WHERE uuid=? AND class_id IS NULL")) {
            statement.setString(1, classId); statement.setLong(2, System.currentTimeMillis()); statement.setString(3, uuid.toString());
            if (statement.executeUpdate() != 1) throw new SQLException("Class already selected or profile not found");
        }
    }

    public synchronized PlayerProfile addExperience(UUID uuid, long amount, int levelCap, int pointsPerLevel, java.util.function.IntToLongFunction requirement) throws SQLException {
        if (amount < 0) throw new IllegalArgumentException("EXP amount must not be negative");
        PlayerProfile p = find(uuid).orElseThrow(() -> new SQLException("Profile not found"));
        long exp = Math.addExact(p.exp(), amount);
        int level = p.level();
        int points = p.statPoints();
        while (level < levelCap) {
            long needed = requirement.applyAsLong(level);
            if (needed <= 0 || exp < needed) break;
            exp -= needed;
            level++;
            points = Math.addExact(points, pointsPerLevel);
        }
        PlayerProfile updated = new PlayerProfile(p.uuid(), p.lastName(), p.classId(), p.evolution(), level, exp, p.rankId(), points, p.str(), p.vit(), p.agi(), p.intelligence(), p.perception());
        save(updated);
        return updated;
    }

    public synchronized PlayerProfile allocateStat(UUID uuid, String stat, int amount) throws SQLException {
        if (amount < 1) throw new IllegalArgumentException("Amount must be positive");
        PlayerProfile p = find(uuid).orElseThrow(() -> new SQLException("Profile not found"));
        if (amount > p.statPoints()) throw new IllegalArgumentException("Not enough stat points");
        int str=p.str(), vit=p.vit(), agi=p.agi(), intelligence=p.intelligence(), perception=p.perception();
        switch (stat.toLowerCase(java.util.Locale.ROOT)) {
            case "str" -> str=Math.addExact(str, amount);
            case "vit" -> vit=Math.addExact(vit, amount);
            case "agi" -> agi=Math.addExact(agi, amount);
            case "int", "intelligence" -> intelligence=Math.addExact(intelligence, amount);
            case "per", "perception" -> perception=Math.addExact(perception, amount);
            default -> throw new IllegalArgumentException("Unknown stat: " + stat);
        }
        PlayerProfile updated = new PlayerProfile(p.uuid(), p.lastName(), p.classId(), p.evolution(), p.level(), p.exp(), p.rankId(), p.statPoints()-amount, str, vit, agi, intelligence, perception);
        save(updated);
        return updated;
    }
}
