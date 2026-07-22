package io.robobites.payment.api;

import io.robobites.payment.domain.PaymentReceipt;
import io.robobites.payment.service.WebhookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhooks/gateway")
public class WebhookController {
    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PaymentReceipt accept(@RequestHeader("X-Robobites-Signature") String signature,
                                 @RequestBody String body) {
        return PaymentReceipt.from(webhookService.accept(signature, body));
    }
}
