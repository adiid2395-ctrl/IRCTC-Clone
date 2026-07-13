package com.example.irctc.dto;

public class PaymentRequest {
    private String pnr;
    private String paymentMethod;
    private String paymentDetails;
    private double amount;

    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentDetails() { return paymentDetails; }
    public void setPaymentDetails(String paymentDetails) { this.paymentDetails = paymentDetails; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
