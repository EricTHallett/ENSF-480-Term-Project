package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.control.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public final class UserInfoDialog {
    public static void showDialog() {
        User user = DatabaseCallbacks.currentUser();
        String message = "Name: " + user.getFirstName() + " " + user.getLastName()
                + "\nEmail: " + user.getEmail()
                + "\nRole: " + user.getRole();
        
        String[] options = user.getRole() == UserRole.CUSTOMER
                ? new String[]{"Edit Profile", "Close"}
                : new String[]{"Close"};
        int choice = JOptionPane.showOptionDialog(null, message, "User Info",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, "Close");
        
        if (choice >= 0 && options[choice].equals("Edit Profile")) {
            CustomerDialog.showUpdateDialog(user.getEmail(), user.getFirstName(), user.getLastName(), values -> {
                DatabaseCallbacks.updateCustomer(values);
                DatabaseCallbacks.signIn(user.getEmail(), UserRole.CUSTOMER);
            });
        }
    }
}
