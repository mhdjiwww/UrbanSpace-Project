/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * Interface OOP untuk memproses metode pembayaran reservasi (Polymorphism).
 * Diimplementasikan oleh CashPayment dan NonCashPayment.
 */
public interface PaymentProcessor {

    String getMethodCode();

    String getDefaultProvider();

    String getInitialStatus();

    String getStatusAfterCustomerPayment();

    void prepareBooking(Booking booking, String requestedProvider);

    static PaymentProcessor forMethod(String method) {
        if ("noncash".equalsIgnoreCase(method)) {
            return new NonCashPayment();
        }
        return new CashPayment();
    }
}