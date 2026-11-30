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

/**
 * This class implements sql calls to the database.
 *
 *
 * @version 1.5
 * @date 2026-11-29
 * @since 1.0
 */

public class FlightDAO implements DAO<Flight> {
    private Connection dbConnect;
    private static final String SELECT_FLIGHT =
            "SELECT f.id, f.airline_code AS airline, f.origin, f.destination, f.departure_time, " +
            "f.arrival_time, f.price_cents, f.total_seats, f.available_seats, f.status FROM Flight f";

    /**
     * constructor that connect database to FlightDAO object
     *
     * @param dbConnect
     */
    public FlightDAO(Connection dbConnect) {
            this.dbConnect = dbConnect;
    }

    /**
     * creates s flight from the result set
     *
     * @param result
     * @return Flight
     * @throws SQLException
     */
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

        Flight flight = new Flight(flightId, airline, origin, destination, departure, arrival, price, totalSeats, availableSeats, status);
        flight.markDeparted();
        return flight;
    }

    /**
     * adds a flight to the database
     *
     * @param flight
     * @throws IllegalArgumentException
     */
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

    /**
     * updates a flight in the database
     *
     * @param flight
     * @throws IllegalArgumentException
     */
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

    /**
     * finds a flight using its id from the database
     *
     * @param id
     * @return Flight
     * @throws IllegalArgumentException
     */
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

    /**
     * finds all flights in the database
     *
     * @return List<Flight>
     * @throws IllegalArgumentException
     */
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
            "f.origin LIKE ?",
            "f.destination LIKE ?",
            "f.departure_time LIKE ?",
            "f.airline_code LIKE ?",
            "f.price_cents <= ?",
            "f.available_seats >= ?"
    };

    /**
     * searches for a flights in the database
     *
     * @param values
     * @return List<Flight>
     * @throws IllegalArgumentException
     */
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

    /**
     * formats the information to be able to be sent properly in the database
     *
     * @param field
     * @param value
     * @return Object
     * @throws IllegalArgumentException
     */
    private static Object toParameter(int field, String value) throws IllegalArgumentException {
        try {
            return switch (field) {
                case 2 -> value + "%";
                case 4 -> Math.round(Double.parseDouble(value) * 100);
                case 5 -> Integer.parseInt(value);
                default -> "%" + value + "%";
            };
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + value + "\" is not a valid number");
        }
    }
}
