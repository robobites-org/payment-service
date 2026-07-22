package io.robobites.payment.api;

import io.robobites.payment.ledger.SettlementReport;
import io.robobites.payment.ledger.SettlementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/settlements")
public class SettlementController {
    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @GetMapping("/daily")
    public SettlementReport daily(@RequestParam String merchantId, @RequestParam(required = false) LocalDate date) {
        LocalDate settlementDate = date == null ? LocalDate.now() : date;
        return settlementService.daily(merchantId, settlementDate);
    }
}
