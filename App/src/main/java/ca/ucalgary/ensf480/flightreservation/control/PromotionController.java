package ca.ucalgary.ensf480.flightreservation.control;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import ca.ucalgary.ensf480.flightreservation.database.UserDAO;
import ca.ucalgary.ensf480.flightreservation.domain.User;
import ca.ucalgary.ensf480.flightreservation.domain.UserRole;

public class PromotionController {
    private final UserDAO users;

    public PromotionController(Connection db) {
        this.users = new UserDAO(db);
    }

    public String claimMonthlyPromotion(User user) {
        if (user == null || user.getRole() != UserRole.CUSTOMER) return null;

        LocalDate today = today();
        LocalDate lastShown = user.getPromotionSentOn();
        if (lastShown != null && YearMonth.from(lastShown).equals(YearMonth.from(today))) return null;

        user.setPromotionSentOn(today);
        users.update(user);

        String month = today.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return "Hi " + user.getFirstName() + ", here is your " + month + " promotion!\n"
                + "Check the Flights screen for this month's fares.";
    }

    private static LocalDate today() {
        String demoDate = System.getProperty("demo.date");
        return demoDate == null ? LocalDate.now() : LocalDate.parse(demoDate);
    }
}
