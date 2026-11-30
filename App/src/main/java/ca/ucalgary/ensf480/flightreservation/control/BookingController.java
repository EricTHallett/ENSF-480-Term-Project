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

/**
 * This class handles modification, cancelilation, booking among other things for the booking object.
 *
 *
 * @version 1.1
 * @date 2026-11-29
 * @since 1.0
 */

public class BookingController {
    private final Connection db;
    private final UserDAO users;
    private final FlightDAO flights;
    private final ReservationDAO reservations;
    private final PaymentDAO payments;

    /**
     * Constructor for the BookingController class, relies heavily on the database
     *
     * @param db
     */

    public BookingController(Connection db) {
        this.db = db;
        this.users = new UserDAO(db);
        this.flights = new FlightDAO(db);
        this.reservations = new ReservationDAO(db);
        this.payments = new PaymentDAO(db);
    }

    /**
     * This function creates a booking for a customer with the help of the inTransaction function.
     *
     * @param email
     * @param flightId
     * @param seats
     * @param payment
     */

    public void book(String email, int flightId, int seats, PaymentMethod payment) {
        inTransaction(() -> {
            User customer = users.findByEmailAndRole(email, UserRole.CUSTOMER); // Find customer in database
            if (customer == null || !customer.isActive())  { //customer not available
                throw new IllegalArgumentException("No active customer with email " + email);
            }

            Flight flight = flights.findById(flightId); // Finds flight using id
            if (flight == null) throw new IllegalArgumentException("Flight " + flightId + " not found"); // no flight found

            reserve(customer, flight, seats, payment); // send information to reserve a booking
        });
    }

    /**
     * modifies the booking for a reservation with the help of the inTransaction function.
     *
     *
     * @param email
     * @param flightId
     * @param newFlightId
     * @param seats
     */

    public void modify(String email, int flightId, int newFlightId, int seats) {
        inTransaction(() -> {
            Reservation current = reservations.findByPassengerAndFlight(email, flightId); //finds current reservation
            if (current == null) throw new IllegalArgumentException("Reservation not found"); // reservation not found
            if (current.getStatus() != ReservationStatus.RESERVED) { // reservation status is not reserved
                throw new IllegalStateException("Only active reservations can be modified");
            }

            // The flight has already departed
            if (current.getFlight().hasDeparted()) throw new IllegalStateException("This flight has already departed");

            // customer account is currently not active
            if (!current.getPassenger().isActive()) {
                throw new IllegalStateException("This customer's account is deactivated");
            }

            if (newFlightId == flightId) {
                // checking in case the seat number does not change
                if (seats == current.getNumSeats()) throw new IllegalStateException("Nothing to change");
                int oldPrice = current.getPriceCents(); // get old price
                current.changeSeats(seats); // update seat number
                reservations.update(current); // update the reservation object
                recordDifference(current, current.getPriceCents() - oldPrice); // record the difference
                return;
            }

            Flight from = current.getFlight(); // where is the flight from
            Flight to = flights.findById(newFlightId); // where is the destination of the flight

            // flight destination is not valid or available
            if (to == null) throw new IllegalArgumentException("Flight " + newFlightId + " not found");

            // checking if new flight is different from old flight
            if (!to.getOrigin().equalsIgnoreCase(from.getOrigin())
                    || !to.getDestination().equalsIgnoreCase(from.getDestination())) {
                throw new IllegalArgumentException("The new flight must have the same origin and destination");
            }

            current.cancel(); // cancel current reservation
            reservations.update(current); // update that information in the reservation object
            record(current, current.getPriceCents(), PaymentStatus.REFUNDED); // record that the old flight was refunded
            reserve(current.getPassenger(), to, seats, current.getPaymentMethod()); // make new reservation
        });
    }

    /**
     * Reserves a booking for a customer.
     *
     *
     * @param customer
     * @param flight
     * @param seats
     * @param payment
     */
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

    /**
     * cancels a booking reservation with the help of the inTransaction function
     *
     * @param email
     * @param flightId
     */

    public void cancel(String email, int flightId) {
        inTransaction(() -> {
            Reservation reservation = reservations.findByPassengerAndFlight(email, flightId);
            if (reservation == null) throw new IllegalArgumentException("Reservation not found");

            reservation.cancel();
            reservations.update(reservation);
            record(reservation, reservation.getPriceCents(), PaymentStatus.REFUNDED);
        });
    }

    /**
     * records the difference for money and payment status.
     *
     * @param reservation
     * @param differenceCents
     */

    private void recordDifference(Reservation reservation, int differenceCents) {
        if (differenceCents > 0) record(reservation, differenceCents, PaymentStatus.PAID);
        if (differenceCents < 0) record(reservation, -differenceCents, PaymentStatus.REFUNDED);
    }

    /**
     * records a payment made by the customer for a specific reservation
     *
     *
     * @param reservation
     * @param amountCents
     * @param status
     */

    private void record(Reservation reservation, int amountCents, PaymentStatus status) {
        payments.add(new Payment(reservation, amountCents, status));

    }

    /**
     * Ensures that all the SQL statements in the function relying on this don't permenantly change the Database until
     * all of the statements are ensured valid.
     *
     * @param work
     */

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