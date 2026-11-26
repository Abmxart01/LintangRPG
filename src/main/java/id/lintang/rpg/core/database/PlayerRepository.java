package id.lintang.rpg.core.database;

import id.lintang.rpg.core.player.PlayerProfile;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/** JDBC persistence for character profiles and progression. */
public final class PlayerRepository {
    private final DatabaseManager database;
    public PlayerRepository(DatabaseManager database) { this.database = database; }
    public synchronized Optional<PlayerProfile> find(UUID uuid) throws SQLException {
        try (PreparedStatement s=database.connection().prepareStatement("SELECT uuid,last_name,class_id,evolution,level,exp,rank_id,stat_points,str,vit,agi,int_stat,per FROM rpg_players WHERE uuid=?")) {
            s.setString(1,uuid.toString()); try(ResultSet r=s.executeQuery()) { if(!r.next()) return Optional.empty(); return Optional.of(new PlayerProfile(UUID.fromString(r.getString("uuid")),r.getString("last_name"),r.getString("class_id"),r.getInt("evolution"),r.getInt("level"),r.getLong("exp"),r.getString("rank_id"),r.getInt("stat_points"),r.getInt("str"),r.getInt("vit"),r.getInt("agi"),r.getInt("int_stat"),r.getInt("per"))); }
        }
    }
    public synchronized PlayerProfile loadOrCreate(UUID uuid,String name) throws SQLException {
        Optional<PlayerProfile> found=find(uuid);
        if(found.isPresent()) { try(PreparedStatement s=database.connection().prepareStatement("UPDATE rpg_players SET last_name=?,updated_at=? WHERE uuid=?")){s.setString(1,name);s.setLong(2,System.currentTimeMillis());s.setString(3,uuid.toString());s.executeUpdate();} PlayerProfile p=found.get();return new PlayerProfile(p.uuid(),name,p.classId(),p.evolution(),p.level(),p.exp(),p.rankId(),p.statPoints(),p.str(),p.vit(),p.agi(),p.intelligence(),p.perception()); }
        long now=System.currentTimeMillis(); try(PreparedStatement s=database.connection().prepareStatement("INSERT INTO rpg_players(uuid,last_name,level,rank_id,created_at,updated_at) VALUES(?,?,1,'E',?,?)")){s.setString(1,uuid.toString());s.setString(2,name);s.setLong(3,now);s.setLong(4,now);s.executeUpdate();}
        return new PlayerProfile(uuid,name,null,0,1,0,"E",0,0,0,0,0,0);
    }
    public synchronized void save(PlayerProfile p) throws SQLException {
        try(PreparedStatement s=database.connection().prepareStatement("UPDATE rpg_players SET last_name=?,class_id=?,evolution=?,level=?,exp=?,rank_id=?,stat_points=?,str=?,vit=?,agi=?,int_stat=?,per=?,updated_at=? WHERE uuid=?")) { s.setString(1,p.lastName());s.setString(2,p.classId());s.setInt(3,p.evolution());s.setInt(4,p.level());s.setLong(5,p.exp());s.setString(6,p.rankId());s.setInt(7,p.statPoints());s.setInt(8,p.str());s.setInt(9,p.vit());s.setInt(10,p.agi());s.setInt(11,p.intelligence());s.setInt(12,p.perception());s.setLong(13,System.currentTimeMillis());s.setString(14,p.uuid().toString());s.executeUpdate(); }
    }
    public synchronized void chooseClass(UUID uuid,String classId) throws SQLException { try(PreparedStatement s=database.connection().prepareStatement("UPDATE rpg_players SET class_id=?,updated_at=? WHERE uuid=? AND class_id IS NULL")){s.setString(1,classId);s.setLong(2,System.currentTimeMillis());s.setString(3,uuid.toString());if(s.executeUpdate()!=1)throw new SQLException("Class already selected or profile missing");} }
    public synchronized void completeQuest(UUID uuid,String questId) throws SQLException { try(PreparedStatement s=database.connection().prepareStatement("INSERT INTO rpg_quest_completion(player_uuid,quest_id,completed_at) VALUES(?,?,?)")){s.setString(1,uuid.toString());s.setString(2,questId);s.setLong(3,System.currentTimeMillis());s.executeUpdate();}catch(java.sql.SQLIntegrityConstraintViolationException ignored){} }
    public synchronized boolean hasQuest(UUID uuid,String questId) throws SQLException { try(PreparedStatement s=database.connection().prepareStatement("SELECT 1 FROM rpg_quest_completion WHERE player_uuid=? AND quest_id=?")){s.setString(1,uuid.toString());s.setString(2,questId);try(ResultSet r=s.executeQuery()){return r.next();}} }
    public synchronized void setEvolution(UUID uuid,int evolution) throws SQLException { try(PreparedStatement s=database.connection().prepareStatement("UPDATE rpg_players SET evolution=?,updated_at=? WHERE uuid=? AND evolution<?")){s.setInt(1,evolution);s.setLong(2,System.currentTimeMillis());s.setString(3,uuid.toString());s.setInt(4,evolution);if(s.executeUpdate()!=1)throw new SQLException("Evolution cannot be changed to requested stage");} }
    public synchronized void setRank(UUID uuid,String rank) throws SQLException { try(PreparedStatement s=database.connection().prepareStatement("UPDATE rpg_players SET rank_id=?,updated_at=? WHERE uuid=?")){s.setString(1,rank);s.setLong(2,System.currentTimeMillis());s.setString(3,uuid.toString());s.executeUpdate();} }
    public synchronized PlayerProfile addExperience(UUID uuid,long amount,int cap,int pointsPerLevel,java.util.function.IntToLongFunction requirement) throws SQLException {
        if(amount<0)throw new IllegalArgumentException("EXP must not be negative");PlayerProfile p=find(uuid).orElseThrow(()->new SQLException("Profile not found"));long exp=Math.addExact(p.exp(),amount);int level=p.level(),points=p.statPoints();while(level<cap){long needed=requirement.applyAsLong(level);if(needed<=0||exp<needed)break;exp-=needed;level++;points=Math.addExact(points,pointsPerLevel);}PlayerProfile n=new PlayerProfile(p.uuid(),p.lastName(),p.classId(),p.evolution(),level,exp,p.rankId(),points,p.str(),p.vit(),p.agi(),p.intelligence(),p.perception());save(n);return n;
    }
    public synchronized PlayerProfile allocateStat(UUID uuid,String stat,int amount) throws SQLException {
        if(amount<1)throw new IllegalArgumentException("Amount must be positive");PlayerProfile p=find(uuid).orElseThrow(()->new SQLException("Profile not found"));if(amount>p.statPoints())throw new IllegalArgumentException("Not enough stat points");int str=p.str(),vit=p.vit(),agi=p.agi(),in=p.intelligence(),per=p.perception();switch(stat.toLowerCase(java.util.Locale.ROOT)){case "str"->str=Math.addExact(str,amount);case "vit"->vit=Math.addExact(vit,amount);case "agi"->agi=Math.addExact(agi,amount);case "int","intelligence"->in=Math.addExact(in,amount);case "per","perception"->per=Math.addExact(per,amount);default->throw new IllegalArgumentException("Unknown stat: "+stat);}PlayerProfile n=new PlayerProfile(p.uuid(),p.lastName(),p.classId(),p.evolution(),p.level(),p.exp(),p.rankId(),p.statPoints()-amount,str,vit,agi,in,per);save(n);return n;
    }
}
