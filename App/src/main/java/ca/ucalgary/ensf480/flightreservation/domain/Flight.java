package ca.ucalgary.ensf480.flightreservation.domain;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * This class represents the object Flight
 *
 *
 * @version 1.2
 * @date 2026-11-20
 * @since 1.0
 */

public class Flight {

    public enum FlightStatus {
        SCHEDULED, FULL, DEPARTED, REMOVED
    }

    private int flightId;
    private String airline;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double price;
    private final int totalSeats; // assumption that the flight seats are immutable
    private int availableSeats;
    private FlightStatus status;

    /**
     * Constructor that creates a flight object
     *
     * @param flightId
     * @param airline
     * @param origin
     * @param destination
     * @param departureTime
     * @param arrivalTime
     * @param price
     * @param totalSeats
     */
    public Flight(int flightId, String airline, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double price, int totalSeats) {
        validate(airline, origin, destination, departureTime, arrivalTime, price);
        if (totalSeats < 1) throw new IllegalArgumentException("Total seats must be at least 1");

        this.flightId = flightId;
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.status = FlightStatus.SCHEDULED;
    }

    /**
     * Constructor specifically for the FlightDAO class
     *
     * @param flightId
     * @param airline
     * @param origin
     * @param destination
     * @param departureTime
     * @param arrivalTime
     * @param price
     * @param totalSeats
     * @param availableSeats
     * @param status
     */
    public Flight(int flightId, String airline, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double price, int totalSeats,
            int availableSeats, FlightStatus status) {
        this(flightId, airline, origin, destination, departureTime, arrivalTime, price, totalSeats);
        if (availableSeats < 0 || availableSeats > totalSeats)
            throw new IllegalArgumentException("AvailableSeats must be between 0 and " + totalSeats);
        this.availableSeats = availableSeats;
        this.status = status;
    }

    /**
     * checks if the flight is bookable
     *
     * @return boolean
     */
    public boolean isBookable() {
        return status == FlightStatus.SCHEDULED
                && !hasDeparted()
                && availableSeats > 0;
    }

    /**
     * checks if there are seats left on the flight
     *
     * @param count
     * @return boolean
     */
    public boolean hasSeats(int count) {
        return availableSeats >= count && count > 0;
    }

    public void reserveSeats(int count) {
        if (!hasSeats(count))
            throw new IllegalArgumentException("Not enough seats available");
        availableSeats -= count;
        if (availableSeats == 0) {
            status = FlightStatus.FULL;
        }
    }

    /**
     * release a count of seat(s) in a flight
     *
     * @param count
     */
    public void releaseSeats(int count) {
        if (count < 1 || availableSeats + count > totalSeats)
            throw new IllegalArgumentException("Invalid seat count");
        availableSeats += count;
        if (status == FlightStatus.FULL) {
            status = FlightStatus.SCHEDULED;
        }
    }

    /**
     * calculate total price for count of seats
     *
     * @param count
     * @return double (total price)
     */
    public double calculateTotal(int count) {
        return price * count;
    }

    /**
     * mark the flight as removed while perserving history
     *
     */
    public void markRemoved() {
        status = FlightStatus.REMOVED; // soft delete for flights, preserves history
    }

    public void markDeparted() {
        if (status != FlightStatus.REMOVED && hasDeparted()) {
            status = FlightStatus.DEPARTED;
        }
    }


    /**
     * Assign the flight id to the id
     *
     * @param id
     */
    public void assignId(int id) {
        if (flightId != 0)
            throw new IllegalArgumentException("Flight already assigned an id");
        if (id < 1)
            throw new IllegalArgumentException("Flight id must be positive");
        this.flightId = id;
    }

    /**
     * retrieves flight id
     *
     * @return int (id)
     */
    public int getId() {
        return flightId;
    }


    /**
     * Checks and applies all the new values together.
     *
     * @param airline
     * @param origin
     * @param destination
     * @param departureTime
     * @param arrivalTime
     * @param price
     */
    public void updateDetails(String airline, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double price) {
        requireEditable();
        validate(airline, origin, destination, departureTime, arrivalTime, price);

        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
    }

    /**
     * Checks to see if a flight has departed
     *
     * @return boolean
     */
    public boolean hasDeparted() {
        return !departureTime.isAfter(LocalDateTime.now());
    }

    /**
     * Checks to see if a flight has arrived
     *
     * @return boolean
     */
    public boolean hasArrived() {
        return !arrivalTime.isAfter(LocalDateTime.now());
    }

    /**
     * Puts all the flight information as a string
     *
     * @return String
     */
    @Override
    public String toString() {
        return "#" + flightId + " " + airline + ": " + origin + " -> " + destination
                + " | " + departureTime
                + " | $" + price
                + " | " + availableSeats + " seats left"
                + " | " + status;
    }

    /**
     * retrieves flight id
     *
     * @return int (flight id)
     */
    public int getFlightId() {
        return flightId;
    }

    /**
     * retrieves airline
     *
     * @return String (airline)
     */
    public String getAirline() {
        return airline;
    }

    /**
     * retrieves origin
     *
     * @return String (origin)
     */
    public String getOrigin() {
        return origin;
    }

    /**
     * retrieves destination
     *
     * @return String (destination)
     */
    public String getDestination() {
        return destination;
    }

    /**
     * retrieves departure time
     *
     * @return LocalDateTime (departure time)
     */
    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    /**
     * retrieves arrival time
     *
     * @return LocalDateTime (arrival time)
     */
    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    /**
     * retrieves price
     *
     * @return double (price)
     */
    public double getPrice() {
        return price;
    }

    /**
     * retrieves total number of seats
     *
     * @return int (total number of seats)
     */
    public int getTotalSeats() {
        return totalSeats;
    }

    /**
     * retrieves available number of seats
     *
     * @return int (number of available seats)
     */
    public int getAvailableSeats() {
        return availableSeats;
    }

    /**
     * retrieves status of the flight
     *
     * @return FLightStatus
     */
    public FlightStatus getStatus() {
        return status;
    }

    /**
     * checks if the text is missing when building
     *
     * @param value
     * @param fieldName
     */
    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(fieldName + " must not be blank");
    }

    /**
     * validates if any of the information would cause an error
     *
     * @param airline
     * @param origin
     * @param destination
     * @param departureTime
     * @param arrivalTime
     * @param price
     */
    private static void validate(String airline, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double price) {
        requireText(airline, "Airline");
        requireText(origin, "Origin");
        requireText(destination, "Destination");
        if (origin.equalsIgnoreCase(destination)) throw new IllegalArgumentException("Origin and destination cannot be the same");
        if (departureTime == null || arrivalTime == null) throw new IllegalArgumentException("Departure or arrival time cannot be null");
        if (arrivalTime.isBefore(departureTime)) throw new IllegalArgumentException("Arrival time cannot be before departure time");
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Price must be zero or more");
    }

    /**
     * Ensures that flights that have been removed or departed can NOT be modified
     *
     */
    private void requireEditable() {
        if (status == FlightStatus.REMOVED || status == FlightStatus.DEPARTED)
            throw new IllegalArgumentException("Cannot modify REMOVED or DEPARTED flights");
    }
}
