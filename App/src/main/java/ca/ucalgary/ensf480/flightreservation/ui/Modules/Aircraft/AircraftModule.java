package ca.ucalgary.ensf480.flightreservation.ui.Modules.Aircraft;

import java.util.function.Consumer;

import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.AircraftDialog;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;
import ca.ucalgary.ensf480.flightreservation.database.DatabaseCallbacks;

public final class AircraftModule implements Module {
    private final Object[][] actionButtons = {
        {"Add Aircraft", (Consumer<String[]>) this::addAircraft, false},
        {"View Aircraft", (Consumer<String[]>) this::viewAircraft},
        {"Update Aircraft", (Consumer<String[]>) this::updateAircraft},
        {"Deactivate Aircraft", (Consumer<String[]>) this::deactivateAircraft},
        {"Reactivate Aircraft", (Consumer<String[]>) this::reactivateAircraft},
    };

    public String[] getSearchFields() {
        return new String[]{"Aircraft Id","Aircraft Model","Seats","Is Active"};
    }


    public Object[][] getActionButtonArray() { return actionButtons; }



    //Module Interface
    public void addAircraft(String[] args) {
        AircraftDialog.showAddDialog(DatabaseCallbacks::addAircraft, new AircraftModule());
    }

    public void viewAircraft(String[] args) {
        JOptionPane.showMessageDialog(null, DatabaseCallbacks.viewAircraft(args),
                "Aircraft Details", JOptionPane.PLAIN_MESSAGE);
    }
    public void updateAircraft(String[] args) {
        AircraftDialog.showUpdateDialog(DatabaseCallbacks::updateAircraft, args);
    }
    public void deactivateAircraft(String[] args) { DatabaseCallbacks.deactivateAircraft(args); }
    public void reactivateAircraft(String[] args) { DatabaseCallbacks.reactivateAircraft(args); }
    public Object[][] searchDatabase(String[] value){
        return DatabaseCallbacks.searchAircraft(value);
    }


    //Callbacks here
    public String[] getTableColumns() { return new String[]{"Aircraft ID", "Aircraft Model", "Seats", "Is Active"}; }
    public Object[][] getTableData() {
        return DatabaseCallbacks.listAircraft();
    }
}
