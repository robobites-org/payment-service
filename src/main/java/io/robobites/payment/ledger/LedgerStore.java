package io.robobites.payment.ledger;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class LedgerStore {
    private final CopyOnWriteArrayList<LedgerEntry> entries = new CopyOnWriteArrayList<>();

    public LedgerEntry save(LedgerEntry entry) {
        entries.add(entry);
        return entry;
    }

    public List<LedgerEntry> findByMerchant(String merchantId) {
        List<LedgerEntry> result = new ArrayList<>();
        for (LedgerEntry entry : entries) {
            if (entry.merchantId().equals(merchantId)) {
                result.add(entry);
            }
        }
        return result;
    }
}
