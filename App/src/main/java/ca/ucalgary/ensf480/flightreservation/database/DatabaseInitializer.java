package ca.ucalgary.ensf480.flightreservation.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * This class initializes the database.
 *
 *
 * @version 1.0
 * @date 2026-11-25
 * @since 1.0
 */

public class DatabaseInitializer {
    /**
     * reintializes the database
     *
     * @param args
     * @throws SQLException
     * @throws IOException
     */
    public static void main(String[] args) throws SQLException, IOException {
        Files.deleteIfExists(DatabaseManager.getPath());
        createDatabase();
    }

    /**
     * calls the createDatabase if the database is missing
     *
     * @throws SQLException
     * @throws IOException
     */
    public static void createIfMissing() throws SQLException, IOException {
        Path path = DatabaseManager.getPath();
        if (!Files.exists(path) || Files.size(path) == 0) {
            createDatabase();
        }
    }

    /**
     * private function that creates the database instance
     *
     * @throws SQLException
     * @throws IOException
     */
    private static void createDatabase() throws SQLException, IOException {
        Connection db = DatabaseManager.getInstance().getConnection();
        try (Statement stmt = db.createStatement();
            InputStream is = DatabaseInitializer.class.getResourceAsStream("/seed.sql")) {
                stmt.executeUpdate(new String(is.readAllBytes(), StandardCharsets.UTF_8));
            }
    }
}
