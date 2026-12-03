package com.traverse.protocoladapter.adapter;

import com.traverse.protocoladapter.domain.enums.EventType;

import java.time.Instant;

/**
 * Canonical shape produced by a {@link ProtocolAdapter} before persistence.
 * Kept separate from the {@code ShipmentEvent} entity so adapters don't need
 * to know about Partner/MappingRule associations.
 */
public record ParsedShipmentEvent(
        EventType eventType,
        String referenceNumber,
        String location,
        Instant occurredAt
) {
}
