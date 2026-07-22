package io.robobites.payment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.robobites.payment.domain.GatewayEvent;
import io.robobites.payment.domain.PaymentRecord;
import io.robobites.payment.domain.PaymentStatus;
import io.robobites.payment.gateway.GatewaySignatureVerifier;
import io.robobites.payment.ledger.LedgerService;
import io.robobites.payment.repo.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
    private final GatewaySignatureVerifier verifier;
    private final PaymentRepository paymentRepository;
    private final LedgerService ledgerService;
    private final ObjectMapper mapper;

    public WebhookService(GatewaySignatureVerifier verifier, PaymentRepository paymentRepository,
                          LedgerService ledgerService, ObjectMapper mapper) {
        this.verifier = verifier;
        this.paymentRepository = paymentRepository;
        this.ledgerService = ledgerService;
        this.mapper = mapper;
    }

    public PaymentRecord accept(String signature, String body) {
        if (!verifier.matches(signature, body)) {
            throw new IllegalArgumentException("Gateway event was not accepted");
        }
        GatewayEvent event = readEvent(body);
        PaymentRecord payment = paymentRepository.findById(event.paymentId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + event.paymentId()));
        PaymentRecord updated = apply(event, payment);
        paymentRepository.save(updated);
        return updated;
    }

    private GatewayEvent readEvent(String body) {
        try {
            return mapper.readValue(body, GatewayEvent.class);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Gateway event body could not be read", ex);
        }
    }

    private PaymentRecord apply(GatewayEvent event, PaymentRecord payment) {
        if ("payment.captured".equals(event.type())) {
            PaymentRecord captured = payment.withCaptured(event.amountCents(), event.gatewayReference());
            ledgerService.recordCapture(captured);
            return captured;
        }
        if ("payment.refunded".equals(event.type())) {
            PaymentRecord refunded = payment.withRefund(event.amountCents());
            ledgerService.recordRefund(refunded, event.amountCents(), "gateway");
            return refunded;
        }
        return payment.withStatus(payment.status() == null ? PaymentStatus.AUTHORIZED : payment.status(), event.gatewayReference());
    }
}
