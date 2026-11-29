package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;

public class AircraftController {
    private final AircraftDAO fleet;

    public AircraftController(Connection db) {
        this.fleet = new AircraftDAO(db);
    }

    public void add(String model, int seats) {
        fleet.add(new Aircraft(0, model, seats, true));
    }

    public void update(int aircraftId, int seats) {
        Aircraft aircraft = find(aircraftId);
        aircraft.setSeats(seats);
        fleet.update(aircraft);
    }

    public void setActive(int aircraftId, boolean active) {
        Aircraft aircraft = find(aircraftId);
        if (aircraft.isActive() == active) {
            throw new IllegalStateException("This aircraft is already " + (active ? "active" : "inactive"));
        }

        aircraft.setActive(active);
        fleet.update(aircraft);
    }

    public Aircraft find(int aircraftId) {
        Aircraft aircraft = fleet.findById(aircraftId);
        if (aircraft == null) throw new IllegalArgumentException("Aircraft " + aircraftId + " not found");
        return aircraft;
    }
}
