package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

/**
 * This class handles modification, cancellation, booking among other things for the user object.
 *
 *
 * @version 1.1
 * @date 2026-11-25
 * @since 1.0
 */

public class CustomerController {
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private final UserDAO users;

    /**
     * Constructor which connects the database to the CustomerController class
     *
     * @param db
     */
    public CustomerController(Connection db) {
        this.users = new UserDAO(db);
    }

    /**
     * Adds a user to the database
     *
     * @param email
     * @param firstName
     * @param lastName
     */

    public void add(String email, String firstName, String lastName) {
        String address = email.trim().toLowerCase();
        if (!address.matches(EMAIL_PATTERN)) throw new IllegalArgumentException("Enter a valid email address");
        requireNames(firstName, lastName);
        if (users.findByEmail(address) != null) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        users.add(new User(address, UserRole.CUSTOMER, firstName.trim(), lastName.trim(), true, null));
    }

    /**
     * Finds the user in the database
     *
     * @param email
     * @return User object
     */
    public User find(String email) {
        User customer = users.findByEmailAndRole(email, UserRole.CUSTOMER);
        if (customer == null) throw new IllegalArgumentException("Customer not found: " + email);
        return customer;
    }

    /**
     * updates a user in the database
     *
     * @param email
     * @param firstName
     * @param lastName
     */

    public void update(String email, String firstName, String lastName) {
        requireNames(firstName, lastName);
        User customer = find(email);
        customer.setFirstName(firstName.trim());
        customer.setLastName(lastName.trim());
        users.update(customer);
    }

    /**
     * set the status on a customer to active
     *
     * @param email
     * @param active
     */
    public void setActive(String email, boolean active) {
        User customer = find(email);
        if (customer.isActive() == active) {
            throw new IllegalStateException("Customer is already " + (active ? "active" : "inactive"));
        }
        customer.setActive(active);
        users.update(customer);
    }

    /**
     * Checking if firstName and lastName is available
     *
     * @param firstName
     * @param lastName
     */
    private static void requireNames(String firstName, String lastName) {
        if (firstName.isBlank() || lastName.isBlank()) {
            throw new IllegalArgumentException("First and last name are required");
        }
    }
    
}
