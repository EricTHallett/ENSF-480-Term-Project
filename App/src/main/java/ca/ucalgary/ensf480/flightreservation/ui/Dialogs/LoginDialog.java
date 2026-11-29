package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ucalgary.ensf480.flightreservation.database.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public final class LoginDialog {
    public static final String CUSTOMER = "Customer";
    public static final String FLIGHT_AGENT = "Flight Agent";
    public static final String ADMIN = "Admin";
    // temp: no sign-in. Remove before submission.
    public static final String SUPER_USER = "Super User";

    public static String showDialog() {
        String[] roles = {CUSTOMER, FLIGHT_AGENT, ADMIN, SUPER_USER};

        while (true) {
            String role = (String) JOptionPane.showInputDialog(null, "Select role", "Sign in",
                    JOptionPane.QUESTION_MESSAGE, null, roles, roles[0]);
            if (role == null) return null;
            if (role.equals(SUPER_USER) || signIn(role)) return role;
        }
    }

    private static boolean signIn(String role) {
        UserRole userRole = switch (role) {
            case FLIGHT_AGENT -> UserRole.FLIGHT_AGENT;
            case ADMIN -> UserRole.SYSTEM_ADMINISTRATOR;
            default -> UserRole.CUSTOMER;
        };

        JTextField email = new JTextField(20);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 4));
        panel.add(new JLabel("Email"));
        panel.add(email);

        String[] options = userRole == UserRole.CUSTOMER
                ? new String[]{"Sign In", "Register", "Back"}
                : new String[]{"Sign In", "Back"};
        
        while (true) {
            int choice = JOptionPane.showOptionDialog(null, panel, role + "Sign In",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            if (choice < 0 || options[choice].equals("Back")) return false;

            if (options[choice].equals("Register")) {
                register();
                continue;
            }

            try {
                DatabaseCallbacks.signIn(email.getText(), userRole);
                showPromotion();
                return true;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Sign In Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void register() {
        CustomerDialog.showAddDialog(values -> {
            DatabaseCallbacks.addCustomer(values);
            JOptionPane.showMessageDialog(null, "Account created. Sign in with your email.");
        });
    }

    private static void showPromotion() {
        String message = DatabaseCallbacks.monthlyPromotion();
        if (message != null) {
            JOptionPane.showMessageDialog(null, message, "Monthly Promotion", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
