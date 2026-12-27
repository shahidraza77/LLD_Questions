package com.parking.lot.model;

import com.parking.lot.enums.PaymentMode;
import com.parking.lot.enums.PaymentStatus;
import java.time.Instant;
import java.util.Objects;

public class PaymentReceipt {
    private final String receiptId;
    private final String ticketId;
    private final int amount;
    private final PaymentMode paymentMode;
    private final PaymentStatus paymentStatus;
    private final Instant paidAt;

    public PaymentReceipt(
            String receiptId,
            String ticketId,
            int amount,
            PaymentMode paymentMode,
            PaymentStatus paymentStatus,
            Instant paidAt
    ) {
        if (receiptId == null || receiptId.isBlank()) {
            throw new IllegalArgumentException("receiptId must not be blank");
        }
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("ticketId must not be blank");
        }
        this.receiptId = receiptId;
        this.ticketId = ticketId;
        this.amount = amount;
        this.paymentMode = Objects.requireNonNull(paymentMode, "paymentMode must not be null");
        this.paymentStatus = Objects.requireNonNull(paymentStatus, "paymentStatus must not be null");
        this.paidAt = Objects.requireNonNull(paidAt, "paidAt must not be null");
    }

    public String getReceiptId() {
        return receiptId;
    }

    public String getTicketId() {
        return ticketId;
    }

    public int getAmount() {
        return amount;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Instant getPaidAt() {
        return paidAt;
    }
}
