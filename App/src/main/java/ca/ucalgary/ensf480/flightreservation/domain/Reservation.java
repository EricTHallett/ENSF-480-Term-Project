package ca.ucalgary.ensf480.flightreservation.domain;

/**
 * This class represents the object Reservation
 *
 *
 * @version 1.2
 * @date 2026-11-21
 * @since 1.0
 */

public class Reservation {
    private final User passenger;
    private final Flight flight;
    private int numSeats;
    private int priceCents;
    private ReservationStatus status;
    private final PaymentMethod paymentMethod;


    /**
     * Constructor what checks if flight is full
     *
     * @param passenger
     * @param flight
     * @param numSeats
     * @param status
     * @param paymentMethod
     */
    public Reservation(User passenger, Flight flight, int numSeats, ReservationStatus status, PaymentMethod paymentMethod) {
        if (!flight.isBookable()) throw new IllegalStateException("Flight is full, departed, or removed");
        flight.reserveSeats(numSeats);

        this.passenger = passenger;
        this.flight = flight;
        this.numSeats = numSeats;
        this.priceCents = priceFor(flight, numSeats);
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    /**
     * Constructor that does not check for flight full
     *
     * @param passenger
     * @param flight
     * @param numSeats
     * @param priceCents
     * @param status
     * @param paymentMethod
     */
    public Reservation(User passenger, Flight flight, int numSeats, int priceCents,
                       ReservationStatus status, PaymentMethod paymentMethod) {
        this.passenger = passenger;
        this.flight = flight;
        this.numSeats = numSeats;
        this.priceCents = priceCents;
        this.status = status;
        this.paymentMethod = paymentMethod;
    }

    /**
     * calculates the price of the number of seats
     *
     * @param flight
     * @param seats
     * @return int (price of the tickets)
     */
    private static int priceFor(Flight flight, int seats) {
        return (int) Math.round(flight.calculateTotal(seats) * 100);
    }

    /**
     * retrieves the passenger
     *
     * @return User
     */
    public User getPassenger() {
        return passenger;
    }

    /**
     * retrieves the flight
     *
     * @return Flight
     */
    public Flight getFlight() {
        return flight;
    }

    /**
     * retrieves the number of seats
     *
     * @return int (num of seats)
     */
    public int getNumSeats() {
        return numSeats;
    }

    /**
     * adds seats to a reservation
     *
     * @param count
     */
    public void addSeats(int count) {
        flight.reserveSeats(count);
        numSeats += count;
        priceCents = priceFor(flight, numSeats);
    }

    /**
     * removes seats from a reservation
     *
     * @param count
     */
    public void removeSeats(int count) {
        if (numSeats - count <= 0) throw new IllegalArgumentException("Reservation must have at least one seat");

        flight.releaseSeats(count);
        numSeats -= count;
        priceCents = priceFor(flight, numSeats);
    }

    /**
     * retrieves price in cents
     *
     * @return int (price cents)
     */
    public int getPriceCents() {
        return priceCents;
    }

    /**
     * retrieves reservation status
     *
     * @return ReservationStatus
     */
    public ReservationStatus getStatus() {
        return status;
    }

    /**
     * sets the status of the reservation
     *
     * @param status
     */
    public void setStatus(ReservationStatus status) {
        this.status = status;
    }

    /**
     * retrieves the payment method
     *
     * @return PaymentMethod
     */
	public PaymentMethod getPaymentMethod() {
		return paymentMethod;
	}

    /**
     * cancels the instance of the reservation object
     *
     */
    public void cancel() {
        if (status != ReservationStatus.RESERVED) throw new IllegalStateException("Only active reservations can be cancelled");
        if (flight.hasDeparted()) throw new IllegalStateException("This flight has already departed");

        flight.releaseSeats(numSeats);
        status = ReservationStatus.CANCELLED;
    }

    /**
     * changes the number of seats booked for a reservation
     *
     * @param newCount
     */
    public void changeSeats(int newCount) {
        if (newCount < 1) throw new IllegalArgumentException("Book at least one seat");

        if (newCount > numSeats) {
            if (!flight.isBookable()) throw new IllegalStateException("No more seats can be added on this flight");
            addSeats(newCount - numSeats);
        } else if (newCount < numSeats) {
            removeSeats(numSeats - newCount);
        }
    }
}
