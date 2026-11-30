package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.sql.SQLException;

import ca.ucalgary.ensf480.flightreservation.database.FlightDAO;
import ca.ucalgary.ensf480.flightreservation.database.PaymentDAO;
import ca.ucalgary.ensf480.flightreservation.database.ReservationDAO;
import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import ca.ucalgary.ensf480.flightreservation.domain.Payment;
import ca.ucalgary.ensf480.flightreservation.domain.Payment.PaymentStatus;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentMethod;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;
import ca.ucalgary.ensf480.flightreservation.domain.ReservationStatus;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public class BookingController {
    private final Connection db;
    private final UserDAO users;
    private final FlightDAO flights;
    private final ReservationDAO reservations;
    private final PaymentDAO payments;

    public BookingController(Connection db) {
        this.db = db;
        this.users = new UserDAO(db);
        this.flights = new FlightDAO(db);
        this.reservations = new ReservationDAO(db);
        this.payments = new PaymentDAO(db);
    }

    public void book(String email, int flightId, int seats, PaymentMethod payment) {
        inTransaction(() -> {
            User customer = users.findByEmailAndRole(email, UserRole.CUSTOMER);
            if (customer == null || !customer.isActive()) {
                throw new IllegalArgumentException("No active customer with email " + email);
            }

            Flight flight = flights.findById(flightId);
            if (flight == null) throw new IllegalArgumentException("Flight " + flightId + " not found");

            reserve(customer, flight, seats, payment);
        });
    }

    public void modify(String email, int flightId, int newFlightId, int seats) {
        inTransaction(() -> {
            Reservation current = reservations.findByPassengerAndFlight(email, flightId);
            if (current == null) throw new IllegalArgumentException("Reservation not found");
            if (current.getStatus() != ReservationStatus.RESERVED) {
                throw new IllegalStateException("Only active reservations can be modified");
            }

            if (current.getFlight().hasDeparted()) throw new IllegalStateException("This flight has already departed");
            
            if (!current.getPassenger().isActive()) {
                throw new IllegalStateException("This customer's account is deactivated");
            }

            if (newFlightId == flightId) {
                if (seats == current.getNumSeats()) throw new IllegalStateException("Nothing to change");
                int oldPrice = current.getPriceCents();
                current.changeSeats(seats);
                reservations.update(current);
                recordDifference(current, current.getPriceCents() - oldPrice);
                return;
            }

            Flight from = current.getFlight();
            Flight to = flights.findById(newFlightId);
            if (to == null) throw new IllegalArgumentException("Flight " + newFlightId + " not found");
            if (!to.getOrigin().equalsIgnoreCase(from.getOrigin())
                    || !to.getDestination().equalsIgnoreCase(from.getDestination())) {
                throw new IllegalArgumentException("The new flight must have the same origin and destination");
            }

            current.cancel();
            reservations.update(current);
            record(current, current.getPriceCents(), PaymentStatus.REFUNDED);
            reserve(current.getPassenger(), to, seats, current.getPaymentMethod());
        });
    }

    private void reserve(User customer, Flight flight, int seats, PaymentMethod payment) {
        Reservation existing = reservations.findByPassengerAndFlight(customer.getEmail(), flight.getId());
        if (existing != null && existing.getStatus() != ReservationStatus.CANCELLED) {
            throw new IllegalStateException("This customer already has a booking on this flight");
        }

        Reservation booking = new Reservation(customer, flight, seats, ReservationStatus.RESERVED, payment);

        if (existing == null) reservations.add(booking);
        else reservations.update(booking);
        record(booking, booking.getPriceCents(), PaymentStatus.PAID);
    }

    public void cancel(String email, int flightId) {
        inTransaction(() -> {
            Reservation reservation = reservations.findByPassengerAndFlight(email, flightId);
            if (reservation == null) throw new IllegalArgumentException("Reservation not found");

            reservation.cancel();
            reservations.update(reservation);
            record(reservation, reservation.getPriceCents(), PaymentStatus.REFUNDED);
        });
    }

    private void recordDifference(Reservation reservation, int differenceCents) {
        if (differenceCents > 0) record(reservation, differenceCents, PaymentStatus.PAID);
        if (differenceCents < 0) record(reservation, -differenceCents, PaymentStatus.REFUNDED);
    }

    private void record(Reservation reservation, int amountCents, PaymentStatus status) {
        payments.add(new Payment(reservation, amountCents, status));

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