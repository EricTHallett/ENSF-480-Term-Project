package ca.ucalgary.ensf480.flightreservation.ui.Modules.Flights;

import java.util.function.Consumer;
import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.database.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.FlightDialog;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.BookingDialog;

public final class FlightsModule implements Module {
    private final Object[][] actionButtons;

    public FlightsModule(UserRole role) {
        switch (role) {
            case SYSTEM_ADMINISTRATOR:
                actionButtons = new Object[][] {
                    {"Add Flight", (Consumer<String[]>) this::addFlight, false},
                    {"Update Flight", (Consumer<String[]>) this::updateFlight},
                    {"Remove Flight", (Consumer<String[]>) this::removeFlight}
                };
                break;

            case FLIGHT_AGENT:
                actionButtons = new Object[][] {
                    {"Book Flight", (Consumer<String[]>) this::bookFlight},
                };
                break;

            default:
            case CUSTOMER:
                actionButtons = new Object[][] {
                    {"Book Flight", (Consumer<String[]>) this::bookFlight},
                };
                break;
        } 
    }

    public String[] getSearchFields() {
        return new String[]{"Flight Id","Airline","Departure Time","Arrival Time","Total Seats","Available Seats","Price","Origin","Destination","Status"};
    }


    public Object[][] getActionButtonArray() {
        return actionButtons;
    }


    public void bookFlight(String[] row) {
        BookingDialog.showDialog(row[0], DatabaseCallbacks::bookFlight);
    }

    public void addFlight(String[] args) {
        FlightDialog.showAddDialog(DatabaseCallbacks::addFlight);
    }
    public void updateFlight(String[] args) { 
        FlightDialog.showUpdateDialog(DatabaseCallbacks::updateFlight, args);
    }

    public void removeFlight(String[] row) {
        int choice = JOptionPane.showConfirmDialog(null, "Remove flight " + row[0] + "?",
                "Remove Flight", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) DatabaseCallbacks.removeFlight(row);
    }

    public Object[][] searchDatabase(String[] value){
        return DatabaseCallbacks.searchFlight(value);
    }


    //Call backs here
    public String[] getTableColumns() {
        return new String[]{"Flight Id","Airline","Departure Time","Arrival Time","Total Seats","Available Seats","Price","Origin","Destination","Status"};
    }
    public Object[][] getTableData() {
        return DatabaseCallbacks.listFlights();
    }
}
