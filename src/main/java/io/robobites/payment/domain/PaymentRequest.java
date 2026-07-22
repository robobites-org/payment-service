package io.robobites.payment.domain;

import jakarta.validation.constraints.NotBlank;

public record PaymentRequest(
        @NotBlank String orderId,
        @NotBlank String merchantId,
        @NotBlank String customerId,
        int amountCents,
        int tipCents,
        int deliveryFeeCents,
        String currency,
        String paymentMethodToken) {

    public String normalizedCurrency() {
        return currency == null || currency.isBlank() ? "USD" : currency.toUpperCase();
    }
}
