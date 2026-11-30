package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;

import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;


public class LoginController {
    private final UserDAO users;
    private User currentUser;

    public LoginController(Connection db) {
        this.users = new UserDAO(db);
    }

    public void signIn(String email, UserRole role) {
        User user = users.findByEmail(email.trim());
        if (user == null || user.getRole() != role) {
            throw new IllegalArgumentException("No account with that email for this role");
        }
        if (!user.isActive()) throw new IllegalArgumentException("This account has been deactivated");

        currentUser = user;
    }

    public void signOut() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
