package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class FlightDialog {
    private static final String[] DETAILS = {"Airline", "Origin", "Destination",
            "Departure (YYYY-MM-DD HH:MM)", "Arrival (YYYY-MM-DD HH:MM)", "Price"};
    
    public static void showAddDialog(Consumer<String[]> callback) {
        String[] labels = Arrays.copyOf(DETAILS, DETAILS.length + 1);
        labels[DETAILS.length] = "Aircraft ID";
        show("Add Flight", labels, new String[labels.length], false, callback);
    }

    public static void showUpdateDialog(Consumer<String[]> callback, String[] row) {
        String[] labels = new String[DETAILS.length + 1];
        labels[0] = "Flight ID";
        System.arraycopy(DETAILS, 0, labels, 1, DETAILS.length);
        String[] current = {row[0], row[1], row[7], row[8], row[2], row[3], row[6]};
        show("Update Flight", labels, current, true, callback);
    }

    private static void show(String title, String[] labels, String[] current, boolean lockFirst,
            Consumer<String[]> callback) {
        JTextField[] fields = new JTextField[labels.length];
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        for (int i = 0; i < labels.length; i++) {
            fields[i] = new JTextField(current[i], 20);
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }
        if (lockFirst) fields[0].setEditable(false);

        while (true) { 
            int result = JOptionPane.showConfirmDialog(null, panel, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String[] values = Arrays.stream(fields)
                    .map(field -> field.getText().trim())
                    .toArray(String[]::new);
                
            try {
                callback.accept(values);
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}