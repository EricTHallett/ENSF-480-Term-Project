package ca.ucalgary.ensf480.flightreservation.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void main(String[] args) throws SQLException, IOException {
        Files.deleteIfExists(DatabaseManager.getPath());
        createDatabase();
    }

    public static void createIfMissing() throws SQLException, IOException {
        Path path = DatabaseManager.getPath();
        if (!Files.exists(path) || Files.size(path) == 0) {
            createDatabase();
        }
    }

    private static void createDatabase() throws SQLException, IOException {
        Connection db = DatabaseManager.getInstance().getConnection();
        try (Statement stmt = db.createStatement();
            InputStream is = DatabaseInitializer.class.getResourceAsStream("/seed.sql")) {
                stmt.executeUpdate(new String(is.readAllBytes(), StandardCharsets.UTF_8));
            }
    }
}
