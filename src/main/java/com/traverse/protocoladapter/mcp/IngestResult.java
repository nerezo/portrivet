package com.traverse.protocoladapter.mcp;

import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;

import java.time.Instant;
import java.util.UUID;

/**
 * Discriminated result of an ingest_message tool call. MCP tools don't have
 * HTTP status codes to lean on the way the REST endpoint does, so the
 * CREATED/PENDING_APPROVAL/REJECTED outcomes are expressed as an explicit
 * status field instead.
 */
public record IngestResult(
        String status,
        UUID shipmentEventId,
        EventType eventType,
        String referenceNumber,
        String location,
        Instant occurredAt,
        SourceFormat sourceFormat,
        UUID mappingRuleId,
        String message
) {
    public static IngestResult created(ShipmentEvent event) {
        return new IngestResult("CREATED", event.getId(), event.getEventType(), event.getReferenceNumber(),
                event.getLocation(), event.getOccurredAt(), event.getSourceFormat(), null,
                "Event ingested and stored.");
    }

    public static IngestResult pendingApproval(UUID mappingRuleId) {
        return new IngestResult("PENDING_APPROVAL", null, null, null, null, null, null, mappingRuleId,
                "No known mapping for this message shape yet. The agent proposed one - "
                        + "call approve_mapping_rule or reject_mapping_rule with mappingRuleId, then resubmit.");
    }

    public static IngestResult rejected(UUID mappingRuleId) {
        return new IngestResult("REJECTED", null, null, null, null, null, null, mappingRuleId,
                "A human previously rejected the mapping rule for this message shape.");
    }
}
