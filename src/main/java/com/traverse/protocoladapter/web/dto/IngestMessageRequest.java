package com.traverse.protocoladapter.web.dto;

import jakarta.validation.constraints.NotBlank;

public record IngestMessageRequest(
        @NotBlank String partnerCode,
        @NotBlank String rawMessage
) {
}
