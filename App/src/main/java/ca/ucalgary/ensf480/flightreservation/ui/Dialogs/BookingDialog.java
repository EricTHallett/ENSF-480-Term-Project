package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ucalgary.ensf480.flightreservation.database.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.domain.PaymentStrategy;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public final class BookingDialog {
    public static void showDialog(String flightId, Consumer<String[]> callback) {
        JTextField email = new JTextField(20);
        JTextField seats = new JTextField("1", 20);
        JComboBox<PaymentStrategy> payment = new JComboBox<>(PaymentStrategy.values());
        User user = DatabaseCallbacks.currentUser();
        if (user != null && user.getRole() == UserRole.CUSTOMER) {
            email.setText(user.getEmail());
            email.setEditable(false);
        }

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Customer Email"));
        panel.add(email);
        panel.add(new JLabel("Seats"));
        panel.add(seats);
        panel.add(new JLabel("Payment Method"));
        panel.add(payment);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Book Flight " + flightId,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            
            String[] values = {flightId, email.getText().trim(), seats.getText().trim(),
                    String.valueOf(payment.getSelectedItem())};
            
            try {
                callback.accept(values);
                JOptionPane.showMessageDialog(null, "Booking confirmed\nFlight: " + flightId +
                    "\nCustomer: " + values[1] + "\nSeats: " + values[2] + "\nPayment: Paid (" + values[3] + ")");
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(),
                        "Booking Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
