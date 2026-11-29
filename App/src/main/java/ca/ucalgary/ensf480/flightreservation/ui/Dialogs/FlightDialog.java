package ca.ucalgary.ensf480.flightreservation.ui.Dialogs;

import java.awt.GridLayout;
import java.time.DateTimeException;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ca.ucalgary.ensf480.flightreservation.database.AircraftDAO;
import ca.ucalgary.ensf480.flightreservation.database.DatabaseManager;
import ca.ucalgary.ensf480.flightreservation.domain.Aircraft;

public final class FlightDialog {
    public static void showAddDialog(Consumer<String[]> callback) {
        JTextField airline = new JTextField("", 20);
        JTextField origin = new JTextField("", 20);
        JTextField destination = new JTextField("", 20);
        JTextField departureTime = new JTextField("", 20);
        JTextField arrivalTime = new JTextField("", 20);
        JTextField price = new JTextField("", 20);
        JTextField aircraftId = new JTextField("", 20);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Airline"));
        panel.add(airline);
        panel.add(new JLabel("Origin"));
        panel.add(origin);
        panel.add(new JLabel("Destination"));
        panel.add(destination);
        panel.add(new JLabel("Departure Time"));
        panel.add(departureTime);
        panel.add(new JLabel("Arrival Time"));
        panel.add(arrivalTime);
        panel.add(new JLabel("Price"));
        panel.add(price);
        panel.add(new JLabel("Aircraft ID"));
        panel.add(aircraftId);


        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Update Aircraft",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return; 

            try {
                AircraftDAO aircraftDao = new AircraftDAO(DatabaseManager.getInstance().getConnection());
                Aircraft aircraft = aircraftDao.findById(Integer.parseInt(aircraftId.getText().trim()));

                if (aircraft == null) {
                    throw new IllegalArgumentException("Invalid aircraft ID");
                }

                int totalSeats = aircraft.getSeats();

                String[] values = { airline.getText().trim(), origin.getText().trim(),
                    destination.getText().trim(), departureTime.getText().trim(), arrivalTime.getText().trim(), price.getText().trim(), Integer.toString(totalSeats) };

                callback.accept(values);
                return;
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void showUpdateDialog(Consumer<String[]> callback, String[] args) {
        JTextField flightId = new JTextField(args[0], 20);
        JTextField airline = new JTextField(args[1], 20);
        JTextField origin = new JTextField(args[7], 20);
        JTextField destination = new JTextField(args[8], 20);
        JTextField departureTime = new JTextField(args[2], 20);
        JTextField arrivalTime = new JTextField(args[3], 20);
        JTextField price = new JTextField(args[6], 20);

        flightId.setEditable(false);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Flight ID"));
        panel.add(flightId);
        panel.add(new JLabel("Airline"));
        panel.add(airline);
        panel.add(new JLabel("Origin"));
        panel.add(origin);
        panel.add(new JLabel("Destination"));
        panel.add(destination);
        panel.add(new JLabel("Departure Time"));
        panel.add(departureTime);
        panel.add(new JLabel("Arrival Time"));
        panel.add(arrivalTime);
        panel.add(new JLabel("Price"));
        panel.add(price);


        while (true) {
            int result = JOptionPane.showConfirmDialog(null, panel, "Update Aircraft",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return; 

            try {
                String[] values = { flightId.getText().trim(), airline.getText().trim(), origin.getText().trim(),
                            destination.getText().trim(), departureTime.getText().trim(), arrivalTime.getText().trim(), price.getText().trim() };

                callback.accept(values);
                return;
            } catch (IllegalArgumentException | IllegalStateException | DateTimeException e) {
                JOptionPane.showMessageDialog(panel, e.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
