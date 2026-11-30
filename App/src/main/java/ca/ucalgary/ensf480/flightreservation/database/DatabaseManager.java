package ca.ucalgary.ensf480.flightreservation.database;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * This class is the instance of the database. This uses the singleton design pattern to ensure that there is only one
 * database being called
 *
 * @version 1.6
 * @date 2026-11-29
 * @since 1.0
 */

// Design pattern: Singleton. The private constructor and getInstance()
// give the whole application one shared database connection.

public class DatabaseManager {
    private static DatabaseManager instance;

    private static final Path PATH = Path.of(System.getProperty("user.home"), "flightreservation.db").toAbsolutePath();
    private static final String URL = "jdbc:sqlite:" + PATH;
    private Connection connection;

    /**
     * private constructor for making a connection to the database
     *
     */
    private DatabaseManager() {
        try { 
            connection = DriverManager.getConnection(URL);
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }
        }
        catch (SQLException e) {
            throw new RuntimeException("Error initializing database connection", e);
        }
    }

    /**
     * retrieves the only instance of the database
     *
     * @return instance
     */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }

        return instance;
    }

    /**
     * retrieves the connection
     *
     * @return Connection
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * retrieves the path
     *
     * @return
     */
    public static Path getPath() {
        return PATH;
    }
}
