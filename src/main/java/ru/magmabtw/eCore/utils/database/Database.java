package ru.magmabtw.eCore.utils.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private Connection connection;
    private final String path;

    public Database(String path) {
        this.path = path;
    }

    public Connection getConnection() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            return connection;
        }

        connection = DriverManager.getConnection("jdbc:sqlite:" + path);
        return connection;
    }

    public void initialize() {
        try (Statement statement = getConnection().createStatement()) {
            statement.execute("""
                CREATE TABLE IF NOT EXISTS whitelist (
                    username TEXT PRIMARY KEY
                )
            """);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void initializeGlobal() {
        try (Statement statement = getConnection().createStatement()) {
            statement.execute("""
                CREATE TABLE IF NOT EXISTS permissions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    permission TEXT NOT NULL
                )
            """);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
