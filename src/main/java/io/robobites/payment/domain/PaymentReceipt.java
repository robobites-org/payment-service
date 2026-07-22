package io.robobites.payment.domain;

import java.time.Instant;

public record PaymentReceipt(
        String paymentId,
        String orderId,
        String merchantId,
        int authorizedCents,
        int capturedCents,
        int refundedCents,
        String currency,
        PaymentStatus status,
        Instant updatedAt) {

    public static PaymentReceipt from(PaymentRecord payment) {
        return new PaymentReceipt(
                payment.paymentId(),
                payment.orderId(),
                payment.merchantId(),
                payment.authorizedCents(),
                payment.capturedCents(),
                payment.refundedCents(),
                payment.currency(),
                payment.status(),
                payment.updatedAt());
    }
}
