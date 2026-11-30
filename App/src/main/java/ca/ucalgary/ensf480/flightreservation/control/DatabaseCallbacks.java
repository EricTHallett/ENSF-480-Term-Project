package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Locale;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.database.DatabaseManager;
import ca.ucalgary.ensf480.flightreservation.database.FlightDAO;
import ca.ucalgary.ensf480.flightreservation.database.PaymentDAO;
import ca.ucalgary.ensf480.flightreservation.database.ReservationDAO;
import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentMethod;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;
/**
 * Ui's single entry point to the controllers and DAOs. This uses a Facade design pattern
 *
 *
 * @version 1.3
 * @date 2026-11-25
 * @since 1.0
 */
// Design pattern: Facade. The UI's single entry point to the controllers and DAOs.

public final class DatabaseCallbacks {

    private static final Connection DB = DatabaseManager.getInstance().getConnection();
    private static final FlightDAO FLIGHTS = new FlightDAO(DB);
    private static final ReservationDAO RESERVATIONS = new ReservationDAO(DB);
    private static final UserDAO USERS = new UserDAO(DB);
    private static final AircraftDAO AIRCRAFT = new AircraftDAO(DB);
    private static final PaymentDAO PAYMENTS = new PaymentDAO(DB);
    private static final BookingController BOOKINGS = new BookingController(DB);
    private static final CustomerController CUSTOMERS = new CustomerController(DB);
    private static final LoginController LOGIN = new LoginController(DB);
    private static final PromotionController PROMOTIONS = new PromotionController(DB);
    private static final FlightController FLIGHT_MANAGER = new FlightController(DB);
    private static final AircraftController FLEET_MANAGER = new AircraftController(DB);

    /**
     * Private constructor
     *
     */
    private DatabaseCallbacks() {}

    // Flights

    /**
     * Searches for a flight in the database
     *
     * @param args
     * @return information about Flight
     */
    public static Object[][] searchFlight(String[] args) {
        return toFlightRows(FLIGHTS.search(args));
    }

    /**
     * Adds a flight in the database
     *
     * @param args
     */
    public static void addFlight(String[] args) {
        FLIGHT_MANAGER.add(args[0], args[1], args[2], parseTime(args[3]), parseTime(args[4]),
                parsePrice(args[5]), parseNumber(args[6], "AircraftId"));
    }

    /**
     * updates a flight in the database
     *
     * @param args
     */
    public static void updateFlight(String[] args) {
        FLIGHT_MANAGER.update(parseNumber(args[0], "Flight ID"), args[1], args[2], args[3],
                parseTime(args[4]), parseTime(args[5]), parsePrice(args[6]));
    }

    /**
     * removes a flight from the database
     *
     * @param args
     */
    public static void removeFlight(String[] args) {
        FLIGHT_MANAGER.remove(parseNumber(args[0], "Flight ID"));
    }

    /**
     * Parses the time from a String
     *
     * @param text
     * @return LocalDateTime object parsed
     */
    public static LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text.trim().replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter times as YYYY-MM-DD HH:MM");
        }
    }

    /**
     * parses a price from a String
     *
     * @param text
     * @return double
     */
    private static double parsePrice(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number");
        }
    }

    /**
     * finds all flights in the database to list them
     *
     * @return a list of flights
     */
    public static Object[][] listFlights() {
        return toFlightRows(FLIGHTS.findAll());
    }

    /**
     * Helper function to digest information form the database to rows
     *
     * @param flights
     * @return Object[][] to have all the flight rows
     */
    private static Object[][] toFlightRows(List<Flight> flights) {
        DateTimeFormatter time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        return flights.stream()
                .map(f -> new Object[]{f.getId(), f.getAirline(), f.getDepartureTime().format(time),
                        f.getArrivalTime().format(time), f.getTotalSeats(), f.getAvailableSeats(),
                        String.format(Locale.ROOT, "%.2f", f.getPrice()), f.getOrigin(),
                        f.getDestination(), f.getStatus().name()})
                    .toArray(Object[][]::new);
    }

    /**
     * books a flight in the database
     *
     * @param args
     */

    public static void bookFlight(String[] args) {
        int flightId = parseNumber(args[0], "Flight ID");
        BOOKINGS.book(args[1].trim().toLowerCase(), flightId, parseSeats(args[2]), PaymentMethod.valueOf(args[3]));
    }

    /**
     * modifies the reservation in the databse
     *
     * @param args
     */
    public static void modifyReservation(String[] args) {
        BOOKINGS.modify(args[0], parseNumber(args[1], "Flight ID"),
                parseNumber(args[2], "Flight ID"), parseSeats(args[3]));
    }

    /**
     * parses seat from a String
     *
     * @param text
     * @return int (seat number)
     */

    public static int parseSeats(String text) {
        int seats = parseNumber(text, "Seats");
        if (seats < 1) throw new IllegalArgumentException("Book at least one seat");
        return seats;
    }

    /**
     * parses a number from a String
     *
     * @param text
     * @param name
     * @return int
     */
    public static int parseNumber(String text, String name) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number");
        }
    }

    // Reservations

    /**
     * search for reservation in the database
     *
     * @param args
     * @return Object[][] a row of information about a reservation
     */
    public static Object[][] searchReservation(String[] args) {
        return toReservationRows(RESERVATIONS.search(args, ownerEmail()));
    }

    /**
     * view a reservation in the database
     *
     * @param args
     * @return String (information about the reservation)
     */
    public static String viewReservation(String[] args) {
        Reservation r = RESERVATIONS.findByPassengerAndFlight(args[0], Integer.parseInt(args[1]));
        if (r == null) throw new IllegalArgumentException("Reservation not found");

        User passenger = r.getPassenger();
        Flight flight = r.getFlight();
        DateTimeFormatter time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        String payments = PAYMENTS.findByBooking(passenger.getEmail(), flight.getId()).stream()
                .map(p -> String.format("%s %s $%.2f (%s)", p.getCreatedAt().format(time),
                        p.getStatus(), p.getAmountCents() / 100.0, p.getMethod()))
                .collect(Collectors.joining("\n"));
        
        return String.join("\n",
            "Passenger: " + passenger.getFirstName() + " " + passenger.getLastName(),
            "Email: " + passenger.getEmail(),
            "",
            "Flight: " + flight.getId() + " (" + flight.getAirline() + ")",
            "Route: " + flight.getOrigin() + " to " + flight.getDestination(),
            "Departs: " + flight.getDepartureTime().format(time),
            "Arrives: " + flight.getArrivalTime().format(time),
            "",
            "Seats: " + r.getNumSeats(),
            String.format("Price: $%.2f", r.getPriceCents() / 100.0),
            "Payment method: " + r.getPaymentMethod(),
            "Status: " + r.getStatus(),
            "",
            "Payment history:",
            payments.isEmpty() ? "None" : payments);
    }

    /**
     * cancels a reservation in the database
     *
     * @param args
     */
    public static void cancelReservation(String[] args) {
        BOOKINGS.cancel(args[0], Integer.parseInt(args[1]));
    }

    /**
     * lists all reservations of a user
     *
     * @return Object[][] (list of reservations)
     */
    public static Object[][] listReservations() {
        String[] noFilters = {"", "", "", "", "", ""};
        return toReservationRows(RESERVATIONS.search(noFilters, ownerEmail()));
    }

    /**
     * finds email address of the user and returns it
     *
     * @return String (user email)
     */
    private static String ownerEmail() {
        User user = currentUser();
        return user != null && user.getRole() == UserRole.CUSTOMER ? user.getEmail() : null;
    }

    /**
     * Converts information from the database into useable format
     *
     * @param reservations
     * @return Object[][] (rows of reservation information)
     */
    private static Object[][] toReservationRows(List<Reservation> reservations) {
        return reservations.stream()
                .map(r -> new Object[]{r.getPassenger().getEmail(), r.getFlight().getId(), r.getNumSeats(),
                        String.format(Locale.ROOT, "%.2f", r.getPriceCents() / 100.0),
                        r.getStatus().name(), r.getPaymentMethod()})
                .toArray(Object[][]::new);
    }

    // Customers

    /**
     * Searches for customer in the database
     *
     * @param args
     * @return Object[][] (array of rows of customer information)
     */
    public static Object[][] searchCustomers(String[] args) {
        return toCustomerRows(USERS.searchCustomers(args));
    }

    /**
     * add a customer to the database
     *
     * @param args
     */
    public static void addCustomer(String[] args) {
        CUSTOMERS.add(args[0], args[1], args[2]);
    }

    /**
     * updates a customer in the database
     *
     * @param args
     */
    public static void updateCustomer(String[] args) {
        CUSTOMERS.update(args[0], args[1], args[2]);
    }

    /**
     * view customer in the database
     *
     * @param args
     * @return String (customer details)
     */
    public static String viewCustomer(String[] args) {
        User customer = CUSTOMERS.find(args[0]);
        StringBuilder details = new StringBuilder()
            .append("Name: ").append(customer.getFirstName()).append(' ').append(customer.getLastName())
            .append("\nEmail: ").append(customer.getEmail())
            .append("\nStatus: ").append(customer.isActive() ? "Active" : "Inactive")
            .append("\n\nBooking history:");
        
        List<Reservation> history = RESERVATIONS.findAll().stream()
            .filter(r -> r.getPassenger() != null && r.getPassenger().getEmail().equals(customer.getEmail()))
            .toList();
        if (history.isEmpty()) details.append("\nNone");

        for (Reservation r : history) {
            details.append(String.format("%nFlight %d: %s to %s, %d seat(s), $%.2f, %s",
                    r.getFlight().getId(), r.getFlight().getOrigin(), r.getFlight().getDestination(),
                    r.getNumSeats(), r.getPriceCents() / 100.0, r.getStatus()));
        }
        return details.toString();
    }

    /**
     * set customer status to inactive or false in the databse
     *
     * @param args
     */
    public static void deactivateCustomer(String[] args) {
        CUSTOMERS.setActive(args[0], false);
    }

    /**
     * set customer status to active or true in the database
     *
     * @param args
     */

    public static void reactivateCustomer(String[] args) {
        CUSTOMERS.setActive(args[0], true);
    }

    /**
     * retrieves a list of all customer in the database
     *
     * @return Object[][] (an array of rows of information about a customer)
     */
    public static Object[][] listCustomers() {
        return toCustomerRows(USERS.findAll().stream()
                .filter(u -> u.getRole() == UserRole.CUSTOMER)
                .toList());
    }

    /**
     * Helper function to convert information from the database to useable information
     *
     * @param customers
     * @return Object[][] (array of rows of useable information)
     */
    private static Object[][] toCustomerRows(List<User> customers) {
        return customers.stream()
                .map(u -> new Object[]{u.getEmail(), u.getRole().name(), u.getFirstName(), u.getLastName(),
                        u.isActive(), u.getPromotionSentOn()})
                .toArray(Object[][]::new);
    }

    // Aircraft

    /**
     * searches for a specific aircraft
     *
     * @param args
     * @return Object[][] (array of row of information about a specific aircraft)
     */
    public static Object[][] searchAircraft(String[] args) {
        return AIRCRAFT.findByArgs(args).stream()
                .map(f -> new Object[] { f.getId(), f.getModel(), f.getSeats(), f.isActive() })
                .toArray(Object[][]::new);
    }

    /**
     * add an aircraft to the database
     *
     * @param args
     */
    public static void addAircraft(String[] args) {
        FLEET_MANAGER.add(args[0], parseNumber(args[1], "Seats"));
    }

    /**
     * view an aircraft in the databse
     *
     * @param args
     * @return String (information about the aircraft)
     */
    public static String viewAircraft(String[] args) {
        Aircraft aircraft = FLEET_MANAGER.find(parseNumber(args[0], "Aircraft ID"));

        return String.join("\n",
                "Aircraft ID: " + aircraft.getId(),
                "Model: " + aircraft.getModel(),
                "Seats: " + aircraft.getSeats(),
                "Status: " + (aircraft.isActive() ? "Active" : "Inactive"));
    }

    /**
     * updates an aircraft in the databse
     *
     * @param args
     */
    public static void updateAircraft(String[] args) {
        FLEET_MANAGER.update(parseNumber(args[0], "Aircraft ID"), parseNumber(args[1], "Seats"));
    }

    /**
     * deactivates an aircraft in the database
     *
     * @param args
     */
    public static void deactivateAircraft(String[] args) {
        FLEET_MANAGER.setActive(parseNumber(args[0], "Aircraft ID"), false);
    }

    /**
     * activates an aircraft in the database
     *
     * @param args
     */
    public static void reactivateAircraft(String[] args) {
        FLEET_MANAGER.setActive(parseNumber(args[0], "Aircraft ID"), true);
    }

    /**
     * find all aircrafts in the database
     *
     * @return
     */
    public static Object[][] listAircraft() {
        return AIRCRAFT.findAll().stream()
                .map(a -> new Object[]{a.getId(), a.getModel(), a.getSeats(), a.isActive()})
                .toArray(Object[][]::new);
    }

    // Bottom navigation operations

    /**
     * it sends the email and role to LoginController to sign in
     *
     * @param email
     * @param role
     */
    public static void signIn(String email, UserRole role) {
        LOGIN.signIn(email, role);
    }

    /**
     * it tells LoginController to sign out
     *
     */
    public static void signOut() {
        LOGIN.signOut();
    }

    /**
     * claims the monthly promotion for a current user
     *
     * @return String
     */
    public static String monthlyPromotion() {
        return PROMOTIONS.claimMonthlyPromotion(currentUser());
    }

    /**
     * retrieves the current user from the LoginController
     *
     * @return User
     */
    public static User currentUser() {
        return LOGIN.getCurrentUser();
    }
}
