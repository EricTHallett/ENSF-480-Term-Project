package ca.ucalgary.ensf480.flightreservation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ca.ucalgary.ensf480.flightreservation.domain.Payment;
import ca.ucalgary.ensf480.flightreservation.domain.Payment.PaymentStatus;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentMethod;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;

/**
 * This class implements sql calls to the database.
 *
 *
 * @version 1.1
 * @date 2026-11-27
 * @since 1.0
 */

public class PaymentDAO implements DAO<Payment> {
    private final Connection dbConnect;
    private final ReservationDAO reservations;

    /**
     * constructor that connect the database to the PaymentDAO class
     *
     * @param dbConnect
     */
    public PaymentDAO(Connection dbConnect) {
        this.dbConnect = dbConnect;
        this.reservations = new ReservationDAO(dbConnect);
    }

    /**
     * adds a payment to the database
     *
     * @param payment
     */
    @Override
    public void add(Payment payment) {
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "INSERT INTO Payment (passenger_email, flight_id, amount_cents, method, status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, payment.getReservation().getPassenger().getEmail());
            stmt.setInt(2, payment.getReservation().getFlight().getId());
            stmt.setInt(3, payment.getAmountCents());
            stmt.setString(4, payment.getMethod().name());
            stmt.setString(5, payment.getStatus().name());
            stmt.setString(6, payment.getCreatedAt().toString());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) payment.assignId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error adding payment", e);
        }
    }

    /**
     * updates a payment in the database
     *
     * @param payment
     */
    @Override
    public void update(Payment payment) {
        try (PreparedStatement stmt = dbConnect.prepareStatement(
                "UPDATE Payment SET amount_cents=?, method=?, status=? WHERE id=?")) {
            stmt.setInt(1, payment.getAmountCents());
            stmt.setString(2, payment.getMethod().name());
            stmt.setString(3, payment.getStatus().name());
            stmt.setInt(4, payment.getPaymentId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating payment", e);
        }
    }

    /**
     * creates a payment object from the ResultSet
     *
     * @param result
     * @return Payment
     * @throws SQLException
     */
    @Override
    public Payment createFromResultSet(ResultSet result) throws SQLException {
        Reservation reservation = reservations.findByPassengerAndFlight(
            result.getString("passenger_email"), result.getInt("flight_id"));
        
        return new Payment(result.getInt("id"), reservation, result.getInt("amount_cents"),
                PaymentMethod.valueOf(result.getString("method")),
                PaymentStatus.valueOf(result.getString("status")),
                LocalDateTime.parse(result.getString("created_at")));
    }

    /**
     * finds booking in the database
     *
     * @param passengerEmail
     * @param flightId
     * @return List<Payment>
     */
    public List<Payment> findByBooking(String passengerEmail, int flightId) {
        List<Payment> payments = new ArrayList<>();
        try (PreparedStatement stmt = dbConnect.prepareStatement(
            "SELECT * FROM Payment WHERE passenger_email = ? AND flight_id = ? ORDER BY id")) {
            stmt.setString(1, passengerEmail);
            stmt.setInt(2, flightId);

            try (ResultSet results = stmt.executeQuery()) {
                while (results.next()) payments.add(createFromResultSet(results));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listing payments", e);
        }
        return payments;
    }
}
