/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class NonCashPayment implements PaymentProcessor {

    @Override
    public String getMethodCode() {
        return "noncash";
    }

    @Override
    public String getDefaultProvider() {
        return "Non-cash (QRIS / Transfer / E-Wallet)";
    }

    @Override
    public String getInitialStatus() {
        return "pending_payment";
    }

    @Override
    public String getStatusAfterCustomerPayment() {
        return "waiting_verification";
    }

    @Override
    public void prepareBooking(Booking booking, String requestedProvider) {
        booking.setPaymentMethod(getMethodCode());
        booking.setPaymentProvider(
                (requestedProvider != null && !requestedProvider.trim().isEmpty())
                        ? requestedProvider.trim()
                        : getDefaultProvider()
        );
        booking.setStatus(getInitialStatus());
        booking.setSnapToken(null);
    }
}