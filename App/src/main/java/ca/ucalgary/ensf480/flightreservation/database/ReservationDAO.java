package ca.ucalgary.ensf480.flightreservation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentMethod;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;
import ca.ucalgary.ensf480.flightreservation.domain.ReservationStatus;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

/**
 * This class implements sql calls to the database.
 *
 *
 * @version 1.3
 * @date 2026-11-29
 * @since 1.0
 */

public class ReservationDAO implements DAO<Reservation> {
    private Connection dbConnect;
    private UserDAO userDao;
    private FlightDAO flightDao;

    /**
     * Constructor that connects database to the ReservationDAO class
     *
     * @param dbConnect
     */
    public ReservationDAO(Connection dbConnect) {
        this.dbConnect = dbConnect;
        this.userDao = new UserDAO(dbConnect);
        this.flightDao = new FlightDAO(dbConnect);
    }

    /**
     * adds a reservation to the database
     *
     * @param reservation
     */
    @Override
    public void add(Reservation reservation) {
        flightDao.update(reservation.getFlight());

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                "INSERT INTO Reservation (passenger_email, flight_id, num_seats, price_cents, status, payment_strategy) VALUES (?, ?, ?, ?, ?, ?)");

            stmt.setString(1, reservation.getPassenger().getEmail());
            stmt.setInt(2, reservation.getFlight().getId());
            stmt.setInt(3, reservation.getNumSeats());
            stmt.setInt(4, reservation.getPriceCents());
            stmt.setString(5, reservation.getStatus().name());
            stmt.setString(6, Objects.toString(reservation.getPaymentMethod(), null));

            stmt.executeUpdate();
            stmt.close();
        }
        catch (SQLException e) {
            throw new RuntimeException("Error adding reservation", e);
        }
    }

    /**
     * updates a reservation in the database
     *
     * @param reservation
     */
    @Override
    public void update(Reservation reservation) {
        flightDao.update(reservation.getFlight());

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                "UPDATE Reservation SET num_seats=?, price_cents=?, status=?, payment_strategy=? " +
                 "WHERE passenger_email=? AND flight_id=?");
 
            stmt.setInt(1, reservation.getNumSeats());
            stmt.setInt(2, reservation.getPriceCents());
            stmt.setString(3, reservation.getStatus().name());
            stmt.setString(4, Objects.toString(reservation.getPaymentMethod(), null));
            stmt.setString(5, reservation.getPassenger().getEmail());
            stmt.setInt(6, reservation.getFlight().getId());

            stmt.executeUpdate();
            stmt.close();
        }
        catch (SQLException e) {
            throw new RuntimeException("Error updating reservation", e);
        }
    }

    /**
     * creates a reservation object from the ResultSet
     *
     * @param result
     * @return Reservation
     * @throws SQLException
     */
    @Override
    public Reservation createFromResultSet(ResultSet result) throws SQLException {
        User passenger = userDao.findByEmailAndRole(result.getString("passenger_email"), UserRole.CUSTOMER);
        Flight flight = flightDao.findById(result.getInt("flight_id"));
        int numSeats = result.getInt("num_seats");
        int priceCents = result.getInt("price_cents");
        ReservationStatus status = ReservationStatus.valueOf(result.getString("status"));
        String strategy = result.getString("payment_strategy");
        PaymentMethod paymentMethod = strategy == null ? null : PaymentMethod.valueOf(strategy);

        Reservation reservation = new Reservation(passenger, flight, numSeats, priceCents, status, paymentMethod);
        if (status == ReservationStatus.RESERVED && flight.hasDeparted()) {
            reservation.setStatus(ReservationStatus.FULFILLED);
        }
        return reservation;
    }

    /**
     * Find reservation using passenger and flight information
     *
     * @param passengerEmail
     * @param flightId
     * @return Reservation
     */
    public Reservation findByPassengerAndFlight(String passengerEmail, int flightId) {
        Reservation ret = null;

        try {
            PreparedStatement stmt = dbConnect.prepareStatement(
                "SELECT * FROM Reservation WHERE passenger_email = ? AND flight_id = ?");
            stmt.setString(1, passengerEmail);
            stmt.setInt(2, flightId);

            ResultSet results = stmt.executeQuery();

            while (results.next()) {
                ret = createFromResultSet(results);
            }

            results.close();
            stmt.close();
        }
        catch (SQLException e) {
            throw new RuntimeException("Error searching for user", e);
        }

        return ret;

    }

    /**
     * finds all reservations in the database
     *
     * @return List<Reservation>
     */
    public List<Reservation> findAll() {
        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "SELECT * FROM Reservation ORDER BY passenger_email, flight_id");
             ResultSet results = stmt.executeQuery()) {
            while (results.next()) reservations.add(createFromResultSet(results));
        }
        catch (SQLException e) {
            throw new RuntimeException("Error listing reservations", e);
        }
        return reservations;
    }

    private static final String[] SEARCH_FILTERS = {
        "passenger_email LIKE ?",
        "flight_id = ?",
        "num_seats = ?",
        "price_cents <= ?",
        "status LIKE ?",
        "payment_strategy LIKE ?"
    };

    /**
     * search for reservations in the database with the same ownerEmail
     *
     * @param values
     * @param ownerEmail
     * @return List<Reservation>
     */
    public List<Reservation> search(String[] values, String ownerEmail) {
        StringBuilder sql = new StringBuilder("SELECT * FROM Reservation WHERE 1 = 1");
        List<Object> params = new ArrayList<>();

        if (ownerEmail != null) {
            sql.append(" AND passenger_email = ?");
            params.add(ownerEmail);
        }
        for (int i = 0; i < SEARCH_FILTERS.length; i++) {
            String value = values[i].trim();
            if (value.isEmpty()) continue;
            sql.append(" AND ").append(SEARCH_FILTERS[i]);
            params.add(toParameter(i, value));
        }
        sql.append(" ORDER BY passenger_email, flight_id");

        List<Reservation> reservations = new ArrayList<>();
        try (PreparedStatement stmt = dbConnect.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));

            try (ResultSet results = stmt.executeQuery()) {
                while (results.next()) reservations.add(createFromResultSet(results));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error searching reservations", e);
        }
        return reservations;
    }

    /**
     * converts information to database ready parameters
     *
     * @param field
     * @param value
     * @return Object
     */
    private static Object toParameter(int field, String value) {
        try {
            return switch (field) {
                case 1, 2 -> Integer.parseInt(value);
                case 3 -> Math.round(Double.parseDouble(value) * 100);
                default -> "%" + value + "%";
            };
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("\"" + value + "\" is not a valid number");
        }
    }

    /**
     * Checks if there are any active bookings in database
     *
     * @param flightId
     * @return boolean
     */
    public boolean hasActiveBookings(int flightId) {
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "SELECT 1 FROM Reservation WHERE flight_id = ? AND status = 'RESERVED' LIMIT 1")) {
            stmt.setInt(1, flightId);
            try (ResultSet results = stmt.executeQuery()) {
                return results.next();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error cheching bookings for flight " + flightId, e);
        }
    }
}
