package com.traverse.protocoladapter.mapping;

import java.util.Map;

/**
 * Structured output the agent returns when proposing how a partner's raw
 * message fields map onto our canonical shipment-event schema.
 *
 * fieldMapping: canonical field name (eventType, referenceNumber, occurredAt,
 * location) -> the top-level key in the raw message that holds that value.
 */
public record FieldMappingProposal(
        Map<String, String> fieldMapping,
        String reasoning
) {
}
