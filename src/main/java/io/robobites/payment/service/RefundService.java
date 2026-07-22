package io.robobites.payment.service;

import io.robobites.payment.domain.PaymentRecord;
import io.robobites.payment.domain.RefundRequest;
import io.robobites.payment.gateway.GatewayCharge;
import io.robobites.payment.gateway.PaymentGatewayClient;
import io.robobites.payment.ledger.LedgerService;
import io.robobites.payment.repo.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class RefundService {
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayClient gatewayClient;
    private final LedgerService ledgerService;

    public RefundService(PaymentRepository paymentRepository, PaymentGatewayClient gatewayClient, LedgerService ledgerService) {
        this.paymentRepository = paymentRepository;
        this.gatewayClient = gatewayClient;
        this.ledgerService = ledgerService;
    }

    public PaymentRecord refund(String paymentId, RefundRequest request) {
        PaymentRecord payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
        if (request.amountCents() > payment.capturedCents()) {
            throw new IllegalArgumentException("Refund exceeds captured amount");
        }
        GatewayCharge refund = gatewayClient.refund(payment.paymentId(), request.amountCents(), payment.currency(), request.reason());
        PaymentRecord updated = payment.withRefund(refund.amountCents());
        paymentRepository.save(updated);
        ledgerService.recordRefund(updated, refund.amountCents(), request.requestedBy());
        return updated;
    }
}
