package ca.ucalgary.ensf480.flightreservation.domain;

import java.time.LocalDate;

/**
 * This class represents the object User which includes customer, flight agent and admin
 *
 *
 * @version 1.1
 * @date 2026-11-20
 * @since 1.0
 */

public class User {
    private final String email;
    private UserRole role;
    private String firstName;
    private String lastName;
    private boolean isActive;
    private LocalDate promotionSentOn;

    /**
     * Constructor for the user object
     *
     * @param email
     * @param role
     * @param firstName
     * @param lastName
     * @param isActive
     * @param promotionSentOn
     */
    public User(String email, UserRole role, String firstName, String lastName, boolean isActive, LocalDate promotionSentOn) {
        this.email = email;
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.isActive = isActive;
        this.promotionSentOn = promotionSentOn;
    }

    /**
     * retrieve role of the user
     *
     * @return UserRole
     */
	public UserRole getRole() {
        return role;
    }

    /**
     * sets the role of the user
     *
     * @param role
     */
    public void setRole(UserRole role) {
        this.role = role;
    }

    /**
     * retrieves the email
     *
     * @return String (email of the user)
     */
    public String getEmail() {
        return email;
    }

    /**
     * retrieves first name of the user
     *
     * @return String (first name)
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * sets the first name of the user
     *
     * @param firstName
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * retrieves last name
     *
     * @return String (last name)
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * sets last name
     *
     * @param lastName
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * checks if the user is active
     *
     * @return boolean
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * sets the user to isActive parameter
     *
     * @param isActive
     */
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    /**
     * Sets the date of when the promotion is sent on
     *
     * @param promotionSentOn
     */
	public void setPromotionSentOn(LocalDate promotionSentOn) {
		this.promotionSentOn = promotionSentOn;
	}

    /**
     * retrieves when the promotion was sent
     *
     * @return LocalDate
     */
    public LocalDate getPromotionSentOn() {
        return promotionSentOn;
    }
}
