package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.database.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.domain.User;

public final class UserInfoDialog {
    public static void showDialog() {
        User user = DatabaseCallbacks.currentUser();
        String message = user == null
                ? "Super User (no account"
                : "Name: " + user.getFirstName() + " " + user.getLastName()
                        + "\nEmail: " + user.getEmail()
                        + "\nRole: " + user.getRole();
        

        JOptionPane.showMessageDialog(null, message, "User Info", JOptionPane.PLAIN_MESSAGE);
    }
}
