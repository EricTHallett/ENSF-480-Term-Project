package ca.ucalgary.ensf480.flightreservation.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Payment {
    public enum PaymentStatus {
        PAID, REFUNDED
    }

    private int paymentId;
    private final Reservation reservation;
    private final int amountCents;
    private final PaymentStrategy method;
    private final PaymentStatus status;
    private final LocalDateTime createdAt;

    public Payment(Reservation reservation, int amountCents, PaymentStatus status) {
        this(0, reservation, amountCents, reservation.getPaymentStrategy(), status,
                LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
    }

    public Payment(int paymentId, Reservation reservation, int amountCents, PaymentStrategy method,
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

    public void assignId(int id) {
        if (paymentId != 0) throw new IllegalStateException("Payment already assigned an id");
        this.paymentId = id;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public int getAmountCents() {
        return amountCents;
    }

    public PaymentStrategy getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
