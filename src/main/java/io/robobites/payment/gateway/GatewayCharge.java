package io.robobites.payment.gateway;

public record GatewayCharge(
        String reference,
        int amountCents,
        String currency,
        String state,
        String processedAt) {
}
