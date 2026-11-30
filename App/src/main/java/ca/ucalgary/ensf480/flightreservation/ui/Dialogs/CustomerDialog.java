package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class CustomerDialog {
    public static void showAddDialog(Consumer<String[]> callback) {
        show("Add Customer", "", "", "", true, callback);
    }

    public static void showUpdateDialog(String email, String firstName, String lastName, Consumer<String[]> callback) {
        show("Update Customer", email, firstName, lastName, false, callback);
    }

    private static void show(String title, String currentEmail, String currentFirstName, String currentLastName,
                             boolean emailEditable, Consumer<String[]> callback) {
        JTextField email = new JTextField(currentEmail, 20);
        email.setEditable(emailEditable);
        JTextField firstName = new JTextField(currentFirstName, 20);
        JTextField lastName = new JTextField(currentLastName, 20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Email"));
        panel.add(email);
        panel.add(new JLabel("First Name"));
        panel.add(firstName);
        panel.add(new JLabel("Last Name"));
        panel.add(lastName);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String[] values = {email.getText().trim(), firstName.getText().trim(), lastName.getText().trim()};

            try {
                callback.accept(values);
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}