package ca.ucalgary.ensf480.flightreservation.ui.Modules;

import java.util.function.Consumer;

// Design pattern: Strategy. MainFrame builds each screen through this
// interface, and each module supplies its own search, table, and actions.


public interface Module {
    Object[][] searchDatabase(String[] values);
    String[] getSearchFields();
    Object[][] getActionButtonArray(); // label, Consumer<String[]>, optional false for actions without row selection
    String[] getTableColumns();
    Object[][] getTableData();
}
