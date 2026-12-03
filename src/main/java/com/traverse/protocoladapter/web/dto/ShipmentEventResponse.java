package com.traverse.protocoladapter.web.dto;

import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;

import java.time.Instant;
import java.util.UUID;

public record ShipmentEventResponse(
        UUID id,
        EventType eventType,
        String referenceNumber,
        String location,
        Instant occurredAt,
        SourceFormat sourceFormat
) {
    public static ShipmentEventResponse from(ShipmentEvent event) {
        return new ShipmentEventResponse(
                event.getId(),
                event.getEventType(),
                event.getReferenceNumber(),
                event.getLocation(),
                event.getOccurredAt(),
                event.getSourceFormat()
        );
    }
}
