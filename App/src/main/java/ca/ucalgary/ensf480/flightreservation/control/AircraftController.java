package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;

/**
 * Controls all the ability to modify the Aircraft object and connection with the Database
 *
 * @version 1.0
 * @date 2026-11-28
 * @since 1.0
 */


public class AircraftController {
    private final AircraftDAO fleet;

    /**
     * Constructor that sets the database connection to be able to modify information about an aircraft
     *
     * @param db
     */
    public AircraftController(Connection db) {
        this.fleet = new AircraftDAO(db);
    }

    /**
     * Adds a new aircraft to the database
     *
     * @param model
     * @param seats
     */

    public void add(String model, int seats) {
        // The id is set to 0 as a placeholder and will be modified automatically in the database
        fleet.add(new Aircraft(0, model, seats, true));
    }

    /**
     * Updates an exsisting aircraft object in the database
     *
     * @param aircraftId
     * @param seats
     */

    public void update(int aircraftId, int seats) {
        Aircraft aircraft = find(aircraftId);
        aircraft.setSeats(seats);
        fleet.update(aircraft);
    }

    /**
     * Set an aircraft to active status, only accessible from an admin user
     *
     *
     * @param aircraftId
     * @param active
     */

    public void setActive(int aircraftId, boolean active) {
        Aircraft aircraft = find(aircraftId);
        if (aircraft.isActive() == active) {
            throw new IllegalStateException("This aircraft is already " + (active ? "active" : "inactive"));
        }

        aircraft.setActive(active);
        fleet.update(aircraft);
    }

    /**
     * This functions finds an aircraft in our database by using aircraftId and returns the aircraft object.
     * Only accessible by an admin user
     *
     *
     * @param aircraftId
     * @return Aircraft object
     */

    public Aircraft find(int aircraftId) {
        Aircraft aircraft = fleet.findById(aircraftId);
        if (aircraft == null) throw new IllegalArgumentException("Aircraft " + aircraftId + " not found");
        return aircraft;
    }
}
