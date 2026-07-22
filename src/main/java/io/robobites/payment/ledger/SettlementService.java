package io.robobites.payment.ledger;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SettlementService {
    private static final ZoneId SETTLEMENT_ZONE = ZoneId.of("America/Los_Angeles");
    private final LedgerService ledgerService;

    public SettlementService(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    public SettlementReport daily(String merchantId, LocalDate date) {
        List<LedgerEntry> entries = ledgerService.entriesFor(merchantId).stream()
                .filter(entry -> LocalDate.ofInstant(entry.createdAt(), SETTLEMENT_ZONE).equals(date))
                .toList();
        int captured = entries.stream()
                .filter(entry -> entry.type() == LedgerType.CAPTURE)
                .mapToInt(LedgerEntry::amountCents)
                .sum();
        int refunded = entries.stream()
                .filter(entry -> entry.type() == LedgerType.REFUND)
                .mapToInt(LedgerEntry::amountCents)
                .sum();
        Map<LedgerType, Integer> counts = new EnumMap<>(LedgerType.class);
        for (LedgerEntry entry : entries) {
            counts.merge(entry.type(), 1, Integer::sum);
        }
        return new SettlementReport(merchantId, date, captured, refunded, captured - refunded, counts);
    }
}
