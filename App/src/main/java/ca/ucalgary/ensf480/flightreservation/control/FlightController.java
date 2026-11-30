package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.time.LocalDateTime;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.database.FlightDAO;
import ca.ucalgary.ensf480.flightreservation.database.ReservationDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;


public class FlightController {
    private final FlightDAO flights;
    private final AircraftDAO fleet;
    private final ReservationDAO reservations;

    public FlightController(Connection db) {
        this.flights = new FlightDAO(db);
        this.fleet = new AircraftDAO(db);
        this.reservations = new ReservationDAO(db);
    }

    public void add(String airline, String origin, String destination,
            LocalDateTime departure, LocalDateTime arrival, double price, int aircraftId) {
        Aircraft aircraft = fleet.findById(aircraftId);
        if (aircraft == null || !aircraft.isActive()) throw new IllegalArgumentException("No active aircraft with ID " + aircraftId);
        requireFuture(departure);
        requireRealistic(departure, arrival, price);

        flights.add(new Flight(0, airline, origin, destination, departure, arrival, price, aircraft.getSeats()));
    }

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

    public void remove(int flightId) {
        Flight flight = find(flightId);
        if (!flight.hasDeparted() && reservations.hasActiveBookings(flightId)) {
            throw new IllegalStateException("This flight has active bookings. Ask a flight agent to cancel them first");
        }

        flight.markRemoved();
        flights.update(flight);
    }

    private Flight find(int flightId) {
        Flight flight = flights.findById(flightId);
        if (flight == null) throw new IllegalArgumentException("Flight " + flightId + " not found");
        return flight;
    }

    private static void requireRealistic(LocalDateTime departure, LocalDateTime arrival, double price) {
        if (!arrival.isAfter(departure)) {
            throw new IllegalArgumentException("Arrival time must be after departure time");
        }
        if (price > 10000) throw new IllegalArgumentException("Price can't be more than 10000");
    }

    private static void requireFuture(LocalDateTime departure) {
        if (!departure.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Departure time must be in the future");
        }
    }
}
