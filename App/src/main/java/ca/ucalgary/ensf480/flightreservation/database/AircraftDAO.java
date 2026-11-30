package ca.ucalgary.ensf480.flightreservation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Statement;

import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;

public class AircraftDAO implements DAO<Aircraft> {
    private final Connection dbConnect;

    public AircraftDAO(Connection dbConnect) {
        this.dbConnect = dbConnect;
    }

    @Override
    public Aircraft createFromResultSet(ResultSet result) throws SQLException {
        return new Aircraft(result.getInt("id"), result.getString("aircraft_model"),
                result.getInt("seats"), result.getInt("is_active") == 1);
    }

    @Override
    public void add(Aircraft aircraft) throws IllegalArgumentException {
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "INSERT INTO Aircraft (aircraft_model, seats, is_active) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, aircraft.getModel());
            stmt.setInt(2, aircraft.getSeats());
            stmt.setInt(3, aircraft.isActive() ? 1 : 0);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) aircraft.assignId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Error adding aircraft", e);
        }
    }

    @Override
    public void update(Aircraft aircraft) throws IllegalArgumentException {
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "UPDATE Aircraft SET aircraft_model = ?, seats = ?, is_active = ? WHERE id = ?")) {
            stmt.setString(1, aircraft.getModel());
            stmt.setInt(2, aircraft.getSeats());
            stmt.setInt(3, aircraft.isActive() ? 1 : 0);
            stmt.setInt(4, aircraft.getId());
            stmt.executeUpdate();
            stmt.close();
        } catch (SQLException e) {
            throw new IllegalArgumentException("Error updating aircraft " + aircraft.getId(), e);
        }
    }

    public List<Aircraft> findAll() throws IllegalArgumentException {
        List<Aircraft> fleet = new ArrayList<>();
        try (PreparedStatement stmt = dbConnect.prepareStatement("SELECT * FROM Aircraft ORDER BY id");
                ResultSet results = stmt.executeQuery()) {

            while (results.next())
                fleet.add(createFromResultSet(results));

            results.close();
            stmt.close();
        } catch (SQLException e) {
            throw new IllegalArgumentException("Error listing aircraft", e);
        }
        return fleet;
    }

    public List<Aircraft> findByArgs(String[] args) throws IllegalArgumentException {
        List<Aircraft> fleet = new ArrayList<>();

        String query = """
            SELECT * FROM Aircraft 
            WHERE id LIKE ? AND
            aircraft_model LIKE ? AND 
            seats LIKE ? AND
            CASE WHEN is_active = 1
                THEN 'true' ELSE 'false' END LIKE ?
            ORDER BY id
        """;

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(query);

            for (int i = 0; i < args.length; i++) {
                stmt.setString(i + 1, "%" + args[i].trim() + "%");
            }

            ResultSet results = stmt.executeQuery();

            while (results.next()) {
                fleet.add(createFromResultSet(results));
            }

            results.close();
            stmt.close();
        } 
        catch (SQLException e) {
            throw new IllegalArgumentException("Error listing aircraft", e);
        }

        return fleet;
    };

    public Aircraft findById(int id) throws IllegalArgumentException {
        Aircraft ret = null;

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                "SELECT * FROM Aircraft WHERE id = ?");
            stmt.setInt(1, id);

            ResultSet results = stmt.executeQuery();

            while (results.next()) {
                ret = createFromResultSet(results);
            }

            results.close();
            stmt.close();
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error searching for aircraft", e);
        }

        return ret;

    }
}
