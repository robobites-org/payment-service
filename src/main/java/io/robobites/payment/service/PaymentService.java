package io.robobites.payment.service;

import io.robobites.payment.domain.PaymentRecord;
import io.robobites.payment.domain.PaymentRequest;
import io.robobites.payment.domain.PaymentStatus;
import io.robobites.payment.gateway.GatewayCharge;
import io.robobites.payment.gateway.PaymentGatewayClient;
import io.robobites.payment.ledger.LedgerService;
import io.robobites.payment.repo.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayClient gatewayClient;
    private final LedgerService ledgerService;

    public PaymentService(PaymentRepository paymentRepository, PaymentGatewayClient gatewayClient, LedgerService ledgerService) {
        this.paymentRepository = paymentRepository;
        this.gatewayClient = gatewayClient;
        this.ledgerService = ledgerService;
    }

    public PaymentRecord authorize(PaymentRequest request) {
        int totalCents = request.amountCents() + request.tipCents() + request.deliveryFeeCents();
        GatewayCharge charge = gatewayClient.authorize(
                request.customerId(), totalCents, request.normalizedCurrency(), request.paymentMethodToken());
        PaymentStatus status = "authorized".equals(charge.state()) ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;
        PaymentRecord payment = new PaymentRecord(
                "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12),
                request.orderId(),
                request.merchantId(),
                request.customerId(),
                charge.amountCents(),
                0,
                0,
                charge.currency(),
                status,
                charge.reference(),
                Instant.now(),
                Instant.now());
        paymentRepository.save(payment);
        ledgerService.recordAuthorization(payment);
        return payment;
    }

    public PaymentRecord capture(String paymentId) {
        PaymentRecord payment = find(paymentId);
        GatewayCharge charge = gatewayClient.capture(payment.gatewayReference(), payment.authorizedCents(), payment.currency());
        PaymentRecord captured = payment.withCaptured(charge.amountCents(), charge.reference());
        paymentRepository.save(captured);
        ledgerService.recordCapture(captured);
        return captured;
    }

    public PaymentRecord find(String paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));
    }
}
