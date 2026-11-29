package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public class CustomerController {
    private static final String EMAIL_PATTERN = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
    private final UserDAO users;

    public CustomerController(Connection db) {
        this.users = new UserDAO(db);
    }

    public void add(String email, String firstName, String lastName) {
        String address = email.trim().toLowerCase();
        if (!address.matches(EMAIL_PATTERN)) throw new IllegalArgumentException("Enter a valid email address");
        requireNames(firstName, lastName);
        if (users.findByEmail(address) != null) {
            throw new IllegalArgumentException("An account with this email already exists");
        }

        users.add(new User(address, UserRole.CUSTOMER, firstName.trim(), lastName.trim(), true, null));
    }

    public User find(String email) {
        User customer = users.findByEmailAndRole(email, UserRole.CUSTOMER);
        if (customer == null) throw new IllegalArgumentException("Customer not found: " + email);
        return customer;
    }

    public void update(String email, String firstName, String lastName) {
        requireNames(firstName, lastName);
        User customer = find(email);
        customer.setFirstName(firstName.trim());
        customer.setLastName(lastName.trim());
        users.update(customer);
    }

    public void setActive(String email, boolean active) {
        User customer = find(email);
        if (customer.isActive() == active) {
            throw new IllegalStateException("Customer is already " + (active ? "active" : "inactive"));
        }
        customer.setActive(active);
        users.update(customer);
    }

    private static void requireNames(String firstName, String lastName) {
        if (firstName.isBlank() || lastName.isBlank()) {
            throw new IllegalArgumentException("First and last name are required");
        }
    }
    
}
