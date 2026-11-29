package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class AircraftDialog {
    public static void showAddDialog(Consumer<String[]> callback) {
        JTextField[] fields = {new JTextField(20), new JTextField(20)};
        show("Add Aircraft", new String[]{"Model", "Seats"}, fields, callback);
    }

    public static void showUpdateDialog(Consumer<String[]> callback, String[] row) {
        JTextField[] fields = {new JTextField(row[2], 20)};
        show("Update Aircraft " + row[0] + " (" + row[1] + ")", new String[]{"Seats"}, fields,
                values -> callback.accept(new String[]{row[0], values[0]}));
    }

    private static void show(String title, String[] labels, JTextField[] fields, Consumer<String[]> callback) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            panel.add(fields[i]);
        }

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