package io.robobites.payment.domain;

import java.time.Instant;

public record PaymentRecord(
        String paymentId,
        String orderId,
        String merchantId,
        String customerId,
        int authorizedCents,
        int capturedCents,
        int refundedCents,
        String currency,
        PaymentStatus status,
        String gatewayReference,
        Instant createdAt,
        Instant updatedAt) {

    public PaymentRecord withCaptured(int amountCents, String reference) {
        return new PaymentRecord(paymentId, orderId, merchantId, customerId, authorizedCents,
                amountCents, refundedCents, currency, PaymentStatus.CAPTURED, reference, createdAt, Instant.now());
    }

    public PaymentRecord withRefund(int refundCents) {
        int newRefunded = refundedCents + refundCents;
        PaymentStatus next = newRefunded >= capturedCents ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;
        return new PaymentRecord(paymentId, orderId, merchantId, customerId, authorizedCents,
                capturedCents, newRefunded, currency, next, gatewayReference, createdAt, Instant.now());
    }

    public PaymentRecord withStatus(PaymentStatus next, String reference) {
        return new PaymentRecord(paymentId, orderId, merchantId, customerId, authorizedCents,
                capturedCents, refundedCents, currency, next, reference, createdAt, Instant.now());
    }
}
