package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ucalgary.ensf480.flightreservation.control.DatabaseCallbacks;

public final class ModifyReservationDialog {
    public static void showDialog(String email, String flightId, String seats, Consumer<String[]> callback) {
        JTextField newFlightId = new JTextField(flightId, 20);
        JTextField newSeats = new JTextField(seats, 20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Flight ID"));
        panel.add(newFlightId);
        panel.add(new JLabel("Seats"));
        panel.add(newSeats);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Modify booking for " + email,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;
            
            String[] values = {email, flightId, newFlightId.getText().trim(), newSeats.getText().trim()};

            try {
                callback.accept(values);
                String details = DatabaseCallbacks.viewReservation(new String[]{email, values[2]});
                JOptionPane.showMessageDialog(null, "Booking updated\n\n" + details,
                        "Booking Confirmation", JOptionPane.INFORMATION_MESSAGE);
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(),
                        "Change Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
