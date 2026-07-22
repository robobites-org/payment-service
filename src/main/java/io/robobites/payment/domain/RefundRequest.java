package io.robobites.payment.domain;

import jakarta.validation.constraints.NotBlank;

public record RefundRequest(
        int amountCents,
        @NotBlank String reason,
        @NotBlank String requestedBy) {
}
