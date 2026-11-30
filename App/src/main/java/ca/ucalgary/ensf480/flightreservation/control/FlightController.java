package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.time.LocalDateTime;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.database.FlightDAO;
import ca.ucalgary.ensf480.flightreservation.database.ReservationDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;

/**
 * This class handles modification, cancellation, booking among other things for the flight object.
 *
 *
 * @version 1.2
 * @date 2026-11-29
 * @since 1.0
 */

public class FlightController {
    private final FlightDAO flights;
    private final AircraftDAO fleet;
    private final ReservationDAO reservations;

    /**
     * Constructor that connects the database
     *
     * @param db
     */
    public FlightController(Connection db) {
        this.flights = new FlightDAO(db);
        this.fleet = new AircraftDAO(db);
        this.reservations = new ReservationDAO(db);
    }

    /**
     * adds a flight in the database
     *
     * @param airline
     * @param origin
     * @param destination
     * @param departure
     * @param arrival
     * @param price
     * @param aircraftId
     */
    public void add(String airline, String origin, String destination,
            LocalDateTime departure, LocalDateTime arrival, double price, int aircraftId) {
        Aircraft aircraft = fleet.findById(aircraftId);
        if (aircraft == null || !aircraft.isActive()) throw new IllegalArgumentException("No active aircraft with ID " + aircraftId);
        requireFuture(departure);
        requireRealistic(departure, arrival, price);

        flights.add(new Flight(0, airline, origin, destination, departure, arrival, price, aircraft.getSeats()));
    }

    /**
     * updates the flight in the database
     *
     * @param flightId
     * @param airline
     * @param origin
     * @param destination
     * @param departure
     * @param arrival
     * @param price
     */
    public void update(int flightId, String airline, String origin, String destination,
            LocalDateTime departure, LocalDateTime arrival, double price) {
        Flight flight = find(flightId);
        requireFuture(departure);
        requireRealistic(departure, arrival, price);

        boolean routeChanged = !flight.getOrigin().equalsIgnoreCase(origin)
                || !flight.getDestination().equalsIgnoreCase(destination);
        if (routeChanged && reservations.hasActiveBookings(flightId)) {
            throw new IllegalStateException("The route can't change while this flight has active bookings");
        }

        flight.updateDetails(airline, origin, destination, departure, arrival, price);
        flights.update(flight);
    }


    /**
     * removes a flight in a databse
     *
     * @param flightId
     */
    public void remove(int flightId) {
        Flight flight = find(flightId);
        if (!flight.hasDeparted() && reservations.hasActiveBookings(flightId)) {
            throw new IllegalStateException("This flight has active bookings. Ask a flight agent to cancel them first");
        }

        flight.markRemoved();
        flights.update(flight);
    }

    /**
     * finds a flight in the database
     *
     * @param flightId
     * @return
     */
    private Flight find(int flightId) {
        Flight flight = flights.findById(flightId);
        if (flight == null) throw new IllegalArgumentException("Flight " + flightId + " not found");
        return flight;
    }

    /**
     * checks that the information is realistic such as flight price and arrival vs departure time
     *
     * @param departure
     * @param arrival
     * @param price
     */
    private static void requireRealistic(LocalDateTime departure, LocalDateTime arrival, double price) {
        if (!arrival.isAfter(departure)) {
            throw new IllegalArgumentException("Arrival time must be after departure time");
        }
        if (price > 10000) throw new IllegalArgumentException("Price can't be more than 10000");
    }

    /**
     * requires departure time to be in the future
     *
     * @param departure
     */
    private static void requireFuture(LocalDateTime departure) {
        if (!departure.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Departure time must be in the future");
        }
    }
}
