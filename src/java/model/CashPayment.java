/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

public class CashPayment implements PaymentProcessor {

    @Override
    public String getMethodCode() {
        return "cash";
    }

    @Override
    public String getDefaultProvider() {
        return "Cash (bayar di lokasi)";
    }

    @Override
    public String getInitialStatus() {
        return "pending_payment";
    }

    @Override
    public String getStatusAfterCustomerPayment() {
        return "pending_payment";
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
