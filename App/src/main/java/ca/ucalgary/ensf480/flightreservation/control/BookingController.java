package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.sql.SQLException;

import ca.ucalgary.ensf480.flightreservation.database.FlightDAO;
import ca.ucalgary.ensf480.flightreservation.database.ReservationDAO;
import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentStrategy;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;
import ca.ucalgary.ensf480.flightreservation.domain.ReservationStatus;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public class BookingController {
    private final Connection db;
    private final UserDAO users;
    private final FlightDAO flights;
    private final ReservationDAO reservations;

    public BookingController(Connection db) {
        this.db = db;
        this.users = new UserDAO(db);
        this.flights = new FlightDAO(db);
        this.reservations = new ReservationDAO(db);
    }

    public void book(String email, int flightId, int seats, PaymentStrategy payment) {
        inTransaction(() -> {
            User customer = users.findByEmailAndRole(email, UserRole.CUSTOMER);
            if (customer == null || !customer.isActive()) {
                throw new IllegalArgumentException("No active customer with email " + email);
            }

            Flight flight = flights.findById(flightId);
            if (flight == null) throw new IllegalArgumentException("Flight " + flightId + " not found");

            Reservation existing = reservations.findByPassengerAndFlight(email, flightId);
            if (existing != null && existing.getStatus() != ReservationStatus.CANCELLED) {
                throw new IllegalStateException("This customer already has a booking on this flight");
            }

            Reservation booking = new Reservation(customer, flight, seats, ReservationStatus.RESERVED, payment);

            if (existing == null) reservations.add(booking);
            else reservations.update(booking);
        });
    }

    public void cancel(String email, int flightId) {
        inTransaction(() -> {
            Reservation reservation = reservations.findByPassengerAndFlight(email, flightId);
            if (reservation == null) throw new IllegalArgumentException("Reservation not found");

            reservation.cancel();
            reservations.update(reservation);
        });
    }

    private void inTransaction(Runnable work) {
        try {
            db.setAutoCommit(false);
            try {
                work.run();
                db.commit();
            } catch (RuntimeException | SQLException e) {
                db.rollback();
                throw e;
            } finally {
                db.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Database transaction failed", e);
        }
    }
}
