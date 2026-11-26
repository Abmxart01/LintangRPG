package id.lintang.rpg.core.database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public final class ProgressRepository {
    private final DatabaseManager database;
    public ProgressRepository(DatabaseManager database){this.database=database;}
    public synchronized void addRankProgress(UUID player,String category,long amount)throws SQLException {
        String sql="UPDATE rpg_rank_progress SET amount=amount+? WHERE player_uuid=? AND category=?";
        try(PreparedStatement update=database.connection().prepareStatement(sql)){update.setLong(1,amount);update.setString(2,player.toString());update.setString(3,category);if(update.executeUpdate()==0)try(PreparedStatement insert=database.connection().prepareStatement("INSERT INTO rpg_rank_progress(player_uuid,category,amount) VALUES(?,?,?)")){insert.setString(1,player.toString());insert.setString(2,category);insert.setLong(3,amount);insert.executeUpdate();}}
    }
    public synchronized long rankProgress(UUID player,String category)throws SQLException {try(PreparedStatement s=database.connection().prepareStatement("SELECT amount FROM rpg_rank_progress WHERE player_uuid=? AND category=?")){s.setString(1,player.toString());s.setString(2,category);try(ResultSet r=s.executeQuery()){return r.next()?r.getLong(1):0;}}}
}
