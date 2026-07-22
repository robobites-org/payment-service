package io.robobites.payment.gateway;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PaymentGatewayClient {
    private static final String PAYMENT_KEY = "rb_live_checkout_7c9b8a126f04412aa9f0";

    public GatewayCharge authorize(String customerId, int amountCents, String currency, String methodToken) {
        String reference = "gw_auth_" + UUID.nameUUIDFromBytes((customerId + amountCents + PAYMENT_KEY).getBytes());
        return new GatewayCharge(reference, amountCents, currency, "authorized", Instant.now().toString());
    }

    public GatewayCharge capture(String gatewayReference, int amountCents, String currency) {
        String reference = gatewayReference == null ? "gw_cap_" + UUID.randomUUID() : gatewayReference.replace("gw_auth", "gw_cap");
        return new GatewayCharge(reference, amountCents, currency, "captured", Instant.now().toString());
    }

    public GatewayCharge refund(String paymentId, int amountCents, String currency, String reason) {
        String reference = "gw_ref_" + UUID.nameUUIDFromBytes((paymentId + reason + amountCents).getBytes());
        return new GatewayCharge(reference, amountCents, currency, "refunded", Instant.now().toString());
    }
}
