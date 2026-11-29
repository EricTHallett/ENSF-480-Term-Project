package ca.ucalgary.ensf480.flightreservation.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.stream.Collectors;

import ca.ucalgary.ensf480.flightreservation.control.BookingController;
import ca.ucalgary.ensf480.flightreservation.control.CustomerController;
import ca.ucalgary.ensf480.flightreservation.control.LoginController;
import ca.ucalgary.ensf480.flightreservation.control.PromotionController;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;
import ca.ucalgary.ensf480.flightreservation.domain.Flight;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentStrategy;
import ca.ucalgary.ensf480.flightreservation.domain.Reservation;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;
import ca.ucalgary.ensf480.flightreservation.control.FlightController;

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

    private DatabaseCallbacks() {}

    // Flights

    public static Object[][] searchFlight(String[] args) {
        return toFlightRows(FLIGHTS.search(args));
    }

    public static void addFlight(String[] args) {
        FLIGHT_MANAGER.add(args[0], args[1], args[2], parseTime(args[3]), parseTime(args[4]),
                parsePrice(args[5]), parseNumber(args[6], "AircraftId"));
    }

    public static void updateFlight(String[] args) {
        FLIGHT_MANAGER.update(parseNumber(args[0], "Flight ID"), args[1], args[2], args[3],
                parseTime(args[4]), parseTime(args[5]), parsePrice(args[6]));
    }

    public static void removeFlight(String[] args) {
        FLIGHT_MANAGER.remove(parseNumber(args[0], "Flight ID"));
    }

    public static LocalDateTime parseTime(String text) {
        try {
            return LocalDateTime.parse(text.trim().replace(' ', 'T'));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Enter times as YYYY-MM-DD HH:MM");
        }
    }

    private static double parsePrice(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number");
        }
    }

    public static Object[][] listFlights() {
        return toFlightRows(FLIGHTS.findAll());
    }

    private static Object[][] toFlightRows(List<Flight> flights) {
        return flights.stream()
                .map(f -> new Object[]{f.getId(), f.getAirline(), f.getDepartureTime(), f.getArrivalTime(),
                        f.getTotalSeats(), f.getAvailableSeats(), f.getPrice(), f.getOrigin(),
                        f.getDestination(), f.getStatus().name()})
                    .toArray(Object[][]::new);
    }

    public static void bookFlight(String[] args) {
        int flightId = parseNumber(args[0], "Flight ID");
        BOOKINGS.book(args[1].trim().toLowerCase(), flightId, parseSeats(args[2]), PaymentStrategy.valueOf(args[3]));
    }

    public static void modifyReservation(String[] args) {
        BOOKINGS.modify(args[0], parseNumber(args[1], "Flight ID"),
                parseNumber(args[2], "Flight ID"), parseSeats(args[3]));
    }

    public static int parseSeats(String text) {
        int seats = parseNumber(text, "Seats");
        if (seats < 1) throw new IllegalArgumentException("Book at least one seat");
        return seats;
    }

    public static int parseNumber(String text, String name) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number");
        }
    }

    // Reservations

    public static Object[][] searchReservation(String[] args) {
        return toReservationRows(RESERVATIONS.search(args, ownerEmail()));
    }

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
            "Payment method: " + r.getPaymentStrategy(),
            "Status: " + r.getStatus(),
            "",
            "Payment history:",
            payments.isEmpty() ? "None" : payments);
    }

    public static void cancelReservation(String[] args) {
        BOOKINGS.cancel(args[0], Integer.parseInt(args[1]));
    }

    public static Object[][] listReservations() {
        String[] noFilters = {"", "", "", "", "", ""};
        return toReservationRows(RESERVATIONS.search(noFilters, ownerEmail()));
    }

    private static String ownerEmail() {
        User user = currentUser();
        return user != null && user.getRole() == UserRole.CUSTOMER ? user.getEmail() : null;
    }

    private static Object[][] toReservationRows(List<Reservation> reservations) {
        return reservations.stream()
                .map(r -> new Object[]{r.getPassenger().getEmail(), r.getFlight().getId(), r.getNumSeats(),
                        r.getPriceCents() / 100.0, r.getStatus().name(), r.getPaymentStrategy()})
                .toArray(Object[][]::new);
    }

    // Customers
    public static Object[][] searchCustomers(String[] args) {
        String sql = """
                SELECT * FROM User
                WHERE email LIKE ?
                AND role LIKE ?
                AND first_name LIKE ?
                AND last_name LIKE ?
                AND CASE WHEN is_active = 1
                        THEN 'true' ELSE 'false' END LIKE ?
                AND COALESCE(promotion_sent_on, '') LIKE ?
                AND role = 'CUSTOMER'
                """;


        ArrayList<Object[]> rows = new ArrayList<>();
        Connection connection = DatabaseManager.getInstance().getConnection();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            for (int i = 0; i < args.length; i++) {
                stmt.setString(i + 1, "%" + args[i].trim() + "%");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getBoolean("is_active"),
                        rs.getString("promotion_sent_on")
                    });
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to retrieve customers", e);
        }

        return rows.toArray(new Object[0][]);
    }

    public static void addCustomer(String[] args) {
        CUSTOMERS.add(args[0], args[1], args[2]);
    }

    public static void updateCustomer(String[] args) {
        CUSTOMERS.update(args[0], args[1], args[2]);
    }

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

    public static void deactivateCustomer(String[] args) {
        CUSTOMERS.setActive(args[0], false);
    }

    public static void reactivateCustomer(String[] args) {
        CUSTOMERS.setActive(args[0], true);
    }

    public static Object[][] listCustomers() {
        return USERS.findAll().stream()
            .filter(u -> u.getRole() == UserRole.CUSTOMER)
            .map(u -> new Object[]{u.getEmail(), u.getRole().name(), u.getFirstName(), u.getLastName(),
                 u.isActive(), u.getPromotionSentOn()})
            .toArray(Object[][]::new);
    }

    // Aircraft

    public static Object[][] searchAircraft(String[] args) {
        return AIRCRAFT.findByArgs(args).stream()
                .map(f -> new Object[] { f.getId(), f.getModel(), f.getSeats(), f.isActive() })
                .toArray(Object[][]::new);
    }

    public static void addAircraft(String[] args) throws IllegalArgumentException {
        AIRCRAFT.add(new Aircraft(Integer.parseInt(args[0]), args[1], Integer.parseInt(args[2]), Boolean.parseBoolean(args[3])));
    }

    public static String viewAircraft(String[] args) {
        Aircraft aircraft = AIRCRAFT.findByArgs(args).get(0);

        return String.format("""
            Model: %s
            Number of Seats: %d
            Status: %s
        """, 
        aircraft.getModel(), 
        aircraft.getSeats(),
        aircraft.isActive() ? "Active" : "Inactive");
    }

    public static void updateAircraft(String[] args) throws IllegalArgumentException {
        Aircraft aircraft = AIRCRAFT.findById(Integer.parseInt(args[0]));
        aircraft.setSeats(Integer.parseInt(args[2]));
        aircraft.setActive(Boolean.parseBoolean(args[3]));

        AIRCRAFT.update(aircraft);
    }

    public static void deactivateAircraft(String[] args) {
        Aircraft aircraft = AIRCRAFT.findByArgs(args).get(0);
        aircraft.setActive(false);
        AIRCRAFT.update(aircraft);
    }

    public static void reactivateAircraft(String[] args) {
        Aircraft aircraft = AIRCRAFT.findByArgs(args).get(0);
        aircraft.setActive(true);
        AIRCRAFT.update(aircraft);
    }

    public static Object[][] listAircraft() {
        return AIRCRAFT.findAll().stream()
                .map(a -> new Object[]{a.getId(), a.getModel(), a.getSeats(), a.isActive()})
                .toArray(Object[][]::new);
    }

    // Bottom navigation operations

    public static void signIn(String email, UserRole role) {
        LOGIN.signIn(email, role);
    }

    public static void signOut() {
        LOGIN.signOut();
    }

    public static String monthlyPromotion() {
        return PROMOTIONS.claimMonthlyPromotion(currentUser());
    }

    public static User currentUser() {
        return LOGIN.getCurrentUser();
    }

    public static void sendPromotion() {
        System.out.println("DatabaseCallbacks.sendPromotion");
    }
}
