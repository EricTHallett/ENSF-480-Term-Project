package ca.ucalgary.ensf480.flightreservation.domain;

/**
 * This class represents the object Aircraft
 *
 *
 * @version 1.1
 * @date 2026-11-20
 * @since 1.0
 */

public class Aircraft {
    private int id;
    private final String model;
    private int seats;
    private boolean isActive;

    /**
     * Constructor that checks if the model is blank or not and then builds an instance of an Aircraft
     *
     * @param id
     * @param model
     * @param seats
     * @param isActive
     */
    public Aircraft(int id, String model, int seats, boolean isActive) {
        if (model == null || model.isBlank()) throw new IllegalArgumentException("Model must not be blank");
        this.id = id;
        this.model = model;
        this.isActive = isActive;
        setSeats(seats);
    }

    /**
     * Assigns id for to an aircraft
     *
     * @param id
     */
    public void assignId(int id) {
        if (this.id != 0) throw new IllegalStateException("Aircraft already has an id");
        this.id = id;
    }

    /**
     * retrieves id from aircraft
     *
     * @return int (id)
     */
    public int getId() { return id; }

    /**
     * retrieves model of the aircraft
     *
     * @return String (model)
     */
    public String getModel() { return model; }

    /**
     * retrieves number of seats in the aircraft
     *
     * @return int (number of seats)
     */
    public int getSeats() { return seats; }

    /**
     * sets the number of seats on the aircraft
     *
     * @param seats
     */
    public void setSeats(int seats) {  
        if (seats < 1) throw new IllegalArgumentException("Seats must be at least 1");
        this.seats = seats;
    }

    /**
     * checks if the aircraft is active or not
     *
     * @return boolean (is active or not)
     */
    public boolean isActive() { return isActive; }

    /**
     * set active status
     *
     * @param isActive
     */
    public void setActive(boolean isActive) { this.isActive = isActive; }
}
