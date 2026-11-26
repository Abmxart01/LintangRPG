package id.lintang.rpg.core.database;

import id.lintang.rpg.LintangRPGPlugin;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicBoolean;

/** Owns the JDBC connection for the selected backend. SQLite is the default backend. */
public final class DatabaseManager implements AutoCloseable {
    private final LintangRPGPlugin plugin;
    private final AtomicBoolean closed = new AtomicBoolean();
    private Connection connection;

    public DatabaseManager(LintangRPGPlugin plugin) { this.plugin = plugin; }

    public synchronized void initialize() throws SQLException {
        String type = plugin.getConfig().getString("storage.type", "sqlite");
        if ("sqlite".equalsIgnoreCase(type)) {
            File file = new File(plugin.getDataFolder(), plugin.getConfig().getString("storage.sqlite-file", "data/lintangrpg.db"));
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) throw new SQLException("Unable to create database directory: " + parent);
            connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            try (Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA foreign_keys = ON");
                statement.execute("PRAGMA journal_mode = WAL");
                statement.execute("PRAGMA busy_timeout = 5000");
            }
        } else if ("mysql".equalsIgnoreCase(type) || "mariadb".equalsIgnoreCase(type)) {
            String host = plugin.getConfig().getString("storage.mysql.host", "localhost");
            int port = plugin.getConfig().getInt("storage.mysql.port", 3306);
            String database = plugin.getConfig().getString("storage.mysql.database", "lintangrpg");
            String user = plugin.getConfig().getString("storage.mysql.username", "lintangrpg");
            String password = plugin.getConfig().getString("storage.mysql.password", "");
            String params = plugin.getConfig().getString("storage.mysql.parameters", "useUnicode=true&characterEncoding=utf8");
            String scheme = "mariadb".equalsIgnoreCase(type) ? "mariadb" : "mysql";
            connection = DriverManager.getConnection("jdbc:" + scheme + "://" + host + ":" + port + "/" + database + "?" + params, user, password);
        } else {
            throw new SQLException("Unsupported storage.type: " + type);
        }
        createSchema();
    }

    private void createSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS rpg_players (uuid VARCHAR(36) PRIMARY KEY, last_name VARCHAR(16) NOT NULL, class_id VARCHAR(32), evolution TINYINT NOT NULL DEFAULT 0, level INT NOT NULL DEFAULT 1, exp BIGINT NOT NULL DEFAULT 0, rank_id VARCHAR(8) NOT NULL DEFAULT 'E', stat_points INT NOT NULL DEFAULT 0, str INT NOT NULL DEFAULT 0, vit INT NOT NULL DEFAULT 0, agi INT NOT NULL DEFAULT 0, int_stat INT NOT NULL DEFAULT 0, per INT NOT NULL DEFAULT 0, created_at BIGINT NOT NULL, updated_at BIGINT NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS rpg_schema_version (version INT PRIMARY KEY)");
            statement.executeUpdate("INSERT INTO rpg_schema_version(version) SELECT 1 WHERE NOT EXISTS (SELECT 1 FROM rpg_schema_version)");
        }
    }

    public synchronized Connection connection() throws SQLException {
        if (closed.get() || connection == null || connection.isClosed()) throw new SQLException("Database is not available");
        return connection;
    }

    @Override public synchronized void close() {
        if (!closed.compareAndSet(false, true)) return;
        if (connection != null) try { connection.close(); } catch (SQLException exception) { plugin.getLogger().severe("Error closing database: " + exception.getMessage()); }
    }
}
