package ca.ucalgary.ensf480.flightreservation.ui.Navigation;

import java.util.function.Consumer;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Aircraft.AircraftModule;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Flights.FlightsModule;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.UserInfoDialog;

public final class AdminNavigation implements Navigation {
    private final Consumer<Module> openModule;
    private final Runnable logout;

    public AdminNavigation(Consumer<Module> openModule, Runnable logout) {
        this.openModule = openModule;
        this.logout = logout;
    }

    public Object[][] getButtons() {
        return new Object[][]{
            {"Flights", (Runnable) () -> openModule.accept(new FlightsModule(UserRole.SYSTEM_ADMINISTRATOR))},
            {"Aircrafts", (Runnable) () -> openModule.accept(new AircraftModule())},
            {"User Info", (Runnable) UserInfoDialog::showDialog},
            {"Logout", logout},
        };
    }
}
