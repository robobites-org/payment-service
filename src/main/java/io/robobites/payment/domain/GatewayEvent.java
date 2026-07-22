package io.robobites.payment.domain;

public record GatewayEvent(
        String type,
        String paymentId,
        String gatewayReference,
        int amountCents,
        String occurredAt) {
}
