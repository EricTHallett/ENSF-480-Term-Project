package ca.ucalgary.ensf480.flightreservation.ui.Modules.Customers;

import java.util.function.Consumer;

import javax.swing.JOptionPane;

import ca.ucalgary.ensf480.flightreservation.control.DatabaseCallbacks;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.CustomerDialog;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;

public final class CustomersModule implements Module {
    private final Object[][] actionButtons = {
        {"View Customer", (Consumer<String[]>) this::viewCustomer, false},
        {"Update Customer", (Consumer<String[]>) this::updateCustomer},
        {"Deactivate Customer", (Consumer<String[]>) this::deactivateCustomer},
        {"Reactivate Customer", (Consumer<String[]>) this::reactivateCustomer},
        {"Add Customer", (Consumer<String[]>) this::addCustomer, false},
    };

    public String[] getSearchFields() {
        return new String[]{"Email", "Role", "First Name", "Last Name", "Is Active", "Promotion Date"};
    }

    public Object[][] getActionButtonArray() { return actionButtons; }

    public void addCustomer(String[] args) {
        CustomerDialog.showAddDialog(DatabaseCallbacks::addCustomer);
    }

    public void viewCustomer(String[] row) {
        JOptionPane.showMessageDialog(null, DatabaseCallbacks.viewCustomer(row),
                "Customer Details", JOptionPane.PLAIN_MESSAGE);
    }

    public void updateCustomer(String[] row) {
        CustomerDialog.showUpdateDialog(row[0], row[2], row[3], DatabaseCallbacks::updateCustomer);
    }

    public void deactivateCustomer(String[] args) { DatabaseCallbacks.deactivateCustomer(args); }

    public void reactivateCustomer(String[] args) { DatabaseCallbacks.reactivateCustomer(args); }

    public Object[][] searchDatabase(String[] value) {
        return DatabaseCallbacks.searchCustomers(value);
    }

    public String[] getTableColumns() { return new String[]{"Email", "Role", "First Name", "Last Name", "Is Active", "Promotion Date"}; }

    public Object[][] getTableData() { return DatabaseCallbacks.listCustomers(); }
}