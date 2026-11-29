package ca.ucalgary.ensf480.flightreservation.database;

import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO implements DAO<Flight> {
    private Connection dbConnect;
    private static final String SELECT_FLIGHT =
            "SELECT f.id, f.airline_code AS airline, f.origin, f.destination, f.departure_time, " +
            "f.arrival_time, f.price_cents, f.total_seats, f.available_seats, f.status FROM Flight f";

    public FlightDAO(Connection dbConnect) {
            this.dbConnect = dbConnect;
    }

    @Override
    public Flight createFromResultSet(ResultSet result) throws SQLException {
        int flightId = result.getInt("id");
        String airline = result.getString("airline");
        String origin = result.getString("origin");
        String destination = result.getString("destination");
        LocalDateTime departure = LocalDateTime.parse(result.getString("departure_time"));
        LocalDateTime arrival = LocalDateTime.parse(result.getString("arrival_time"));
        double price = result.getDouble("price_cents") / 100.0;
        int totalSeats = result.getInt("total_seats");
        int availableSeats = result.getInt("available_seats");
        Flight.FlightStatus status = Flight.FlightStatus.valueOf(result.getString("status"));

        return new Flight(flightId, airline, origin, destination, departure, arrival, price, totalSeats, availableSeats, status);
    }

    @Override
    public void add(Flight flight) throws IllegalArgumentException {
        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                    "INSERT INTO Flight (airline_code, origin, destination, departure_time, arrival_time, total_seats, available_seats," +
                    " price_cents, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, flight.getAirline());
            stmt.setString(2, flight.getOrigin());
            stmt.setString(3, flight.getDestination());
            stmt.setString(4, flight.getDepartureTime().toString());
            stmt.setString(5, flight.getArrivalTime().toString());
            stmt.setInt(6, flight.getTotalSeats());
            stmt.setInt(7, flight.getAvailableSeats());
            stmt.setLong(8, Math.round(flight.getPrice() * 100));
            stmt.setString(9, flight.getStatus().name());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                flight.assignId(keys.getInt(1));
            }
            keys.close();
            stmt.close();
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error adding flight", e);
        }
    }

    @Override
    public void update(Flight flight) throws IllegalArgumentException {
        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                    "UPDATE Flight SET airline_code=?, origin=?, destination=?, departure_time=?, arrival_time=?, available_seats=?, " +
                            "price_cents=?, status=? WHERE id=?");
            stmt.setString(1, flight.getAirline());
            stmt.setString(2, flight.getOrigin());
            stmt.setString(3, flight.getDestination());
            stmt.setString(4, flight.getDepartureTime().toString());
            stmt.setString(5, flight.getArrivalTime().toString());
            stmt.setInt(6, flight.getAvailableSeats());
            stmt.setLong(7, Math.round(flight.getPrice() * 100));
            stmt.setString(8, flight.getStatus().name());
            stmt.setInt(9, flight.getFlightId());

            stmt.executeUpdate();
            stmt.close();
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error updating flight " + flight.getFlightId(), e);
        }
    }

    public Flight findById(int id) throws IllegalArgumentException {
        Flight ret = null;

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(SELECT_FLIGHT + " WHERE f.id = ?");
            stmt.setInt(1, id);

            ResultSet results = stmt.executeQuery();
            if (results.next()) {
                ret = createFromResultSet(results);
            }

            results.close();
            stmt.close();
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error finding flight " + id, e);
        }
        return ret;
    }

    public List<Flight> findAll() throws IllegalArgumentException {
        List<Flight> flights = new ArrayList<>();

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                    SELECT_FLIGHT + " WHERE f.status <> 'REMOVED' ORDER BY f.departure_time");
            ResultSet results = stmt.executeQuery();

            while (results.next()) {
                flights.add(createFromResultSet(results));
            }

            results.close();
            stmt.close();
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error finding flights", e);
        }
        return flights;
    }

    private static final String[] SEARCH_FILTERS = {
            "f.id = ?",
            "f.airline_code LIKE ?",
            "f.departure_time LIKE ?",
            "f.arrival_time LIKE ?",
            "f.total_seats = ?",
            "f.available_seats >= ?",
            "f.price_cents <= ?",
            "f.origin LIKE ?",
            "f.destination LIKE ?",
            "f.status LIKE ?"
    };

    public List<Flight> search(String[] values) throws IllegalArgumentException {
        StringBuilder sql = new StringBuilder(SELECT_FLIGHT + " WHERE f.status <> 'REMOVED'");
        List<Object> params = new ArrayList<>();

        for (int i = 0; i < SEARCH_FILTERS.length; i++) {
            String value = values[i].trim();
            if (value.isEmpty()) continue;
            sql.append(" AND ").append(SEARCH_FILTERS[i]);
            params.add(toParameter(i, value));
        }
        sql.append(" ORDER BY f.departure_time");

        List<Flight> flights = new ArrayList<>();
        try (PreparedStatement stmt = dbConnect.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));

            try (ResultSet results = stmt.executeQuery()) {
                while (results.next()) flights.add(createFromResultSet(results));
            }
        }
        catch (SQLException e) {
            throw new IllegalArgumentException("Error searching flights", e);
        }
        return flights;
    }

    private static Object toParameter(int field, String value) throws IllegalArgumentException {
        try {
            return switch (field) {
                case 0, 4, 5 -> Integer.parseInt(value);
                case 6 -> Math.round(Double.parseDouble(value) * 100);
                default -> "%" + value + "%";
            };
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + value + "\" is not a valid number");
        }
    }
}
