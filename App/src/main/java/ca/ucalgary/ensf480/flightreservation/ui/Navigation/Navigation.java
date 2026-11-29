package ca.ucalgary.ensf480.flightreservation.ui.Navigation;

// Design pattern: Strategy. Each role's class supplies its own menu,
// and MainFrame uses whichever was chosen at sign-in.

public interface Navigation {
    Object[][] getButtons(); // Each row: label, Runnable callback
}
