package ca.ucalgary.ensf480.flightreservation.ui.Navigation;

import java.util.function.Consumer;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Module;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Flights.FlightsModule;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Reservations.ReservationsModule;
import ca.ucalgary.ensf480.flightreservation.ui.Modules.Customers.CustomersModule;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;
import ca.ucalgary.ensf480.flightreservation.ui.Dialogs.UserInfoDialog;

public final class FlightAgentNavigation implements Navigation {
    private final Consumer<Module> openModule;
    private final Runnable logout;

    public FlightAgentNavigation(Consumer<Module> openModule, Runnable logout) {
        this.openModule = openModule;
        this.logout = logout;
    }

    public Object[][] getButtons() {
        return new Object[][]{
            {"Flights", (Runnable) () -> openModule.accept(new FlightsModule(UserRole.FLIGHT_AGENT))},
            {"Reservations", (Runnable) () -> openModule.accept(new ReservationsModule())},
            {"Customers", (Runnable) () -> openModule.accept(new CustomersModule())},
            {"User Info", (Runnable) UserInfoDialog::showDialog},
            {"Logout", logout},
        };
    }
}
