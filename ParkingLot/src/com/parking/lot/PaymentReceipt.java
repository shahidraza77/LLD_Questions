package com.parking.lot;

public class PaymentReceipt {
    private final String receiptId;
    private final int amount;
    private final PaymentStatus paymentStatus;

    public PaymentReceipt(String receiptId, int amount, PaymentStatus paymentStatus) {
        this.receiptId = receiptId;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public int getAmount() {
        return amount;
    }

    public String getReceiptId() {
        return receiptId;
    }

}
