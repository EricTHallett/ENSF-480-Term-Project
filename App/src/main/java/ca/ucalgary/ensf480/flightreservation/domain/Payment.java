package ca.ucalgary.ensf480.flightreservation.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * This class represents the object Payment
 *
 *
 * @version 1.1
 * @date 2026-11-21
 * @since 1.0
 */

public class Payment {
    public enum PaymentStatus {
        PAID, REFUNDED
    }

    private int paymentId;
    private final Reservation reservation;
    private final int amountCents;
    private final PaymentMethod method;
    private final PaymentStatus status;
    private final LocalDateTime createdAt;

    /**
     * Constructor for payment
     *
     * @param reservation
     * @param amountCents
     * @param status
     */
    public Payment(Reservation reservation, int amountCents, PaymentStatus status) {
        this(0, reservation, amountCents, reservation.getPaymentMethod(), status,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    /**
     * Constructor. Checks that the payment details is not missing and payment amount is not negative.
     *
     * @param paymentId
     * @param reservation
     * @param amountCents
     * @param method
     * @param status
     * @param createdAt
     */
    public Payment(int paymentId, Reservation reservation, int amountCents, PaymentMethod method,
            PaymentStatus status, LocalDateTime createdAt) {
        if (reservation == null || method == null || status == null || createdAt == null)
            throw new IllegalArgumentException("Payment is missing details");
        if (amountCents < 0) throw new IllegalArgumentException("Payment amount cannot be negative");

        this.paymentId = paymentId;
        this.reservation = reservation;
        this.amountCents = amountCents;
        this.method = method;
        this.status = status;
        this.createdAt = createdAt;
    }

    /**
     * sets the id of the payment
     *
     * @param id
     */
    public void assignId(int id) {
        if (paymentId != 0) throw new IllegalStateException("Payment already assigned an id");
        this.paymentId = id;
    }

    /**
     * retrieves payment id
     *
     * @return int (payment id)
     */
    public int getPaymentId() {
        return paymentId;
    }

    /**
     * retrieves reservation
     *
     * @return Reservation
     */
    public Reservation getReservation() {
        return reservation;
    }

    /**
     * retrieves amount of cents or price
     *
     * @return int (amount of cents)
     */
    public int getAmountCents() {
        return amountCents;
    }

    /**
     * retrieves payment method
     *
     * @return PaymentMethod
     */
    public PaymentMethod getMethod() {
        return method;
    }

    /**
     * retrieves status of the payment
     *
     * @return PaymentStatus
     */
    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * retrieves the time the payment was created at
     *
     * @return LocalDateTime
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
