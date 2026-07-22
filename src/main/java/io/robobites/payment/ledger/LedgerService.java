package io.robobites.payment.ledger;

import io.robobites.payment.domain.PaymentRecord;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class LedgerService {
    private final LedgerStore ledgerStore;

    public LedgerService(LedgerStore ledgerStore) {
        this.ledgerStore = ledgerStore;
    }

    public void recordAuthorization(PaymentRecord payment) {
        append(payment, LedgerType.AUTHORIZATION, payment.authorizedCents(), "checkout");
    }

    public void recordCapture(PaymentRecord payment) {
        append(payment, LedgerType.CAPTURE, payment.capturedCents(), "dispatch");
    }

    public void recordRefund(PaymentRecord payment, int amountCents, String actor) {
        append(payment, LedgerType.REFUND, amountCents, actor);
    }

    public List<LedgerEntry> entriesFor(String merchantId) {
        return ledgerStore.findByMerchant(merchantId);
    }

    private void append(PaymentRecord payment, LedgerType type, int amountCents, String actor) {
        ledgerStore.save(new LedgerEntry(
                "led_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12),
                payment.paymentId(),
                payment.merchantId(),
                type,
                amountCents,
                payment.currency(),
                actor,
                Instant.now()));
    }
}
