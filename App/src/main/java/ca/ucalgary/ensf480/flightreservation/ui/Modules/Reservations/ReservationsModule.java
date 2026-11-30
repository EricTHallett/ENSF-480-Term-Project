package ca.ucalgary.ensf480.flightreservation.ui.Modules.Reservations;

import java.util.function.Consumer;

import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.control.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.ModifyReservationDialog;

public final class ReservationsModule implements Module {

    private final Object[][] actionButtons = {
        {"View Reservation", (Consumer<String[]>) this::viewReservation},
        {"Cancel Reservation", (Consumer<String[]>) this::cancelReservation},
        {"Modify Reservation", (Consumer<String[]>) this::modifyReservation}
    };

    public String[] getSearchFields() {
        return new String[]{"Email", "Flight Id", "Booked Seats", "Max Price", "Status", "Payment"};
    }

    public Object[][] getActionButtonArray() { return actionButtons; }

    public void viewReservation(String[] row) {
        JOptionPane.showMessageDialog(null, DatabaseCallbacks.viewReservation(row),
                "Reservation Details", JOptionPane.PLAIN_MESSAGE);
    }
    
    public void cancelReservation(String[] args) {
        int choice = JOptionPane.showConfirmDialog(null, "Cancel the booking for " + args[0] + " on flight " + args[1] + "?",
                "Cancel Reservation", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) DatabaseCallbacks.cancelReservation(args);
    }

    public void modifyReservation(String[] row) {
        if (!row[4].equals("RESERVED")) throw new IllegalStateException("Only active reservations can be modified");
        ModifyReservationDialog.showDialog(row[0], row[1], row[2], DatabaseCallbacks::modifyReservation);
    }
    
    public Object[][] searchDatabase(String[] value){
        return DatabaseCallbacks.searchReservation(value);
    }

    //Data Base Callbacks go here
    public String[] getTableColumns() { return new String[]{"Email", "Flight Id", "Booked Seats", "Price", "Status","Payment"}; }
    public Object[][] getTableData() {
        return DatabaseCallbacks.listReservations();
    }
}

