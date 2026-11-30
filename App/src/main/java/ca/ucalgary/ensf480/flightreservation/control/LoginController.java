package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

/**
 * This class handles sign in, signOut and getCurrentUser.
 *
 *
 * @version 1.1
 * @date 2026-11-29
 * @since 1.0
 */

public class LoginController {
    private final UserDAO users;
    private User currentUser;

    /**
     * Constructor that connect LoginController to the database
     *
     * @param db
     */
    public LoginController(Connection db) {
        this.users = new UserDAO(db);
    }

    /**
     * Signs the user in and ensures that email and role are all valid
     *
     * @param email
     * @param role
     */
    public void signIn(String email, UserRole role) {
        User user = users.findByEmail(email.trim());
        if (user == null || user.getRole() != role) {
            throw new IllegalArgumentException("No account with that email for this role");
        }
        if (!user.isActive()) throw new IllegalArgumentException("This account has been deactivated");

        currentUser = user;
    }

    /**
     * Signs out the current user by removing instance to null
     *
     */
    public void signOut() {
        currentUser = null;
    }

    /**
     * retrieves current user (getter)
     *
     * @return User
     */
    public User getCurrentUser() {
        return currentUser;
    }
}
