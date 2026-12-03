package com.traverse.protocoladapter.adapter;

import com.traverse.protocoladapter.domain.enums.EventType;

/**
 * Normalizes a raw partner status string into the canonical {@link EventType}.
 * Shared by deterministic adapters and the agent-assisted mapping flow so
 * both paths agree on what counts as, e.g., "delivered".
 */
public final class EventTypeMapper {

    private EventTypeMapper() {
    }

    public static EventType fromRawStatus(String rawStatus) {
        String normalized = rawStatus.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        return switch (normalized) {
            case "PICKUP", "PICKED_UP" -> EventType.PICKUP;
            case "IN_TRANSIT", "TRANSIT" -> EventType.IN_TRANSIT;
            case "DELIVERED", "DELIVERY" -> EventType.DELIVERED;
            case "EXCEPTION", "FAILED", "DELAYED" -> EventType.EXCEPTION;
            default -> throw new AdapterParseException("Unknown status value: " + rawStatus);
        };
    }
}
