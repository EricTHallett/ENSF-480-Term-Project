package ca.ucalgary.ensf480.flightreservation.domain;

/**
 * This enum represents the valid stats of the reservation status
 *
 *
 * @version 1.0
 * @date 2026-11-21
 * @since 1.0
 */

public enum ReservationStatus {
    RESERVED,   // Seats are reserved but flight has not yet flown
    FULFILLED,  // Seats are reserved and flight has been flown
    CANCELLED,  // Reservation was cancelled before the flight was flown
}
