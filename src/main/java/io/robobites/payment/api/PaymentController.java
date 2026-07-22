package io.robobites.payment.api;

import io.robobites.payment.domain.PaymentReceipt;
import io.robobites.payment.domain.PaymentRequest;
import io.robobites.payment.domain.RefundRequest;
import io.robobites.payment.service.PaymentService;
import io.robobites.payment.service.RefundService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final RefundService refundService;

    public PaymentController(PaymentService paymentService, RefundService refundService) {
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

    @PostMapping("/authorizations")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentReceipt authorize(@Valid @RequestBody PaymentRequest request) {
        return PaymentReceipt.from(paymentService.authorize(request));
    }

    @PostMapping("/{paymentId}/capture")
    public PaymentReceipt capture(@PathVariable String paymentId) {
        return PaymentReceipt.from(paymentService.capture(paymentId));
    }

    @PostMapping("/{paymentId}/refunds")
    public PaymentReceipt refund(@PathVariable String paymentId, @Valid @RequestBody RefundRequest request) {
        return PaymentReceipt.from(refundService.refund(paymentId, request));
    }
}
