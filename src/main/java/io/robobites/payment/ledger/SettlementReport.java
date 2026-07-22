package io.robobites.payment.ledger;

import java.time.LocalDate;
import java.util.Map;

public record SettlementReport(
        String merchantId,
        LocalDate date,
        int capturedCents,
        int refundedCents,
        int netCents,
        Map<LedgerType, Integer> entryCounts) {
}
