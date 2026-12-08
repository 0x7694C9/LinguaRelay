package com.aurora.database;

import com.aurora.LinguaRelay;
import com.aurora.model.PlayerLanguage;
import com.aurora.util.TLog;

import java.io.File;
import java.sql.*;
import java.util.Optional;
import java.util.UUID;
import java.sql.Connection;

public class DatabaseManager
{
    private final LinguaRelay plugin;
    private Connection connection;

    public DatabaseManager(LinguaRelay plugin)
    {
        this.plugin = plugin;
    }

    public void init()
    {
        try {
            File dbFile = new File(plugin.getDataFolder(), "translations.db");
            if (!dbFile.getParentFile().exists())
                dbFile.getParentFile().mkdirs();

            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());

            try (Statement stmt = connection.createStatement())
            {
                stmt.execute("""
                        CREATE TABLE IF NOT EXISTS player_languages (
                            uuid TEXT PRIMARY KEY,
                            language_code TEXT NOT NULL DEFAULT 'en'
                        )
                        """);
            }

            TLog.info("Database initialized successfully.");
        }
        catch (ClassNotFoundException | SQLException e)
        {
            TLog.error("Failed to initialize database", e);
        }
    }

    public void close()
    {
        try
        {
            if (connection != null && !connection.isClosed())
                connection.close();
        }
        catch (SQLException e)
        {
            TLog.error("Failed to close database connection", e);
        }
    }

    public Optional<PlayerLanguage> getPlayerLanguage(UUID uuid)
    {
        String sql = "SELECT language_code FROM player_languages WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql))
        {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return Optional.of(new PlayerLanguage(uuid, rs.getString("language_code")));
        }
        catch (SQLException e)
        {
            TLog.error("Failed to fetch language for {0}", uuid, e);
        }
        return Optional.empty();
    }

    public void setPlayerLanguage(UUID uuid, String languageCode)
    {
        String sql = """
                INSERT INTO player_languages (uuid, language_code)
                VALUES (?, ?)
                ON CONFLICT(uuid) DO UPDATE SET language_code = excluded.language_code
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql))
        {
            ps.setString(1, uuid.toString());
            ps.setString(2, languageCode);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            TLog.error("Failed to save language for {0}", uuid, e);
        }
    }
}
