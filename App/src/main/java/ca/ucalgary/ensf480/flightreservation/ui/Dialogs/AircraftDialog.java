package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;

public final class AircraftDialog {
    public static void showAddDialog(Consumer<String[]> callback, Module module) {
        ArrayList<JTextField> response = new ArrayList<>();
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        for (String str : module.getTableColumns()) {
            JTextField field = new JTextField(20);

            response.add(field);
            panel.add(new JLabel(str));
            panel.add(field);
        }

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Add Aircraft",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String[] values = response.stream()
                    .map(JTextField::getText)
                    .toArray(String[]::new);

            try {
                callback.accept(values);
                return;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(),
                        "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void showUpdateDialog(Consumer<String[]> callback, String[] args) {
        JTextField id = new JTextField(args[0], 20);
        id.setEditable(false);
        JTextField model = new JTextField(args[1], 20);
        model.setEditable(false);
        JTextField seats = new JTextField(args[2], 20);
        JTextField active = new JTextField(args[3], 20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("ID"));
        panel.add(id);
        panel.add(new JLabel("Model"));
        panel.add(model);
        panel.add(new JLabel("Number of Seats"));
        panel.add(seats);
        panel.add(new JLabel("Status"));
        panel.add(active);

        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Update Aircraft",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String[] values = {id.getText().trim(), model.getText().trim(), seats.getText().trim(), active.getText().trim()};

            try {
                callback.accept(values);
                return;
            } catch (IllegalArgumentException | IllegalStateException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
