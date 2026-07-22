package io.robobites.payment.ledger;

import java.time.Instant;

public record LedgerEntry(
        String id,
        String paymentId,
        String merchantId,
        LedgerType type,
        int amountCents,
        String currency,
        String actor,
        Instant createdAt) {
}
