package com.traverse.protocoladapter.adapter.impl;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.EventTypeMapper;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.adapter.ProtocolAdapter;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Handles a simple, known JSON shape:
 * {
 *   "status": "DELIVERED",
 *   "reference": "SHP-123",
 *   "location": "Lelystad",
 *   "timestamp": "2026-08-12T10:00:00Z"
 * }
 *
 * This is intentionally the *one* format we hand-support in V1. Any partner
 * sending something else falls through to the agent-assisted mapping flow
 * (Phase 2+), which proposes a MappingRule instead of a hardcoded adapter.
 */
@Component
public class JsonProtocolAdapter implements ProtocolAdapter {

    private static final String[] REQUIRED_FIELDS = {"status", "reference", "timestamp"};

    private final ObjectMapper objectMapper;

    public JsonProtocolAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public SourceFormat format() {
        return SourceFormat.JSON;
    }

    @Override
    public boolean supports(String rawMessage) {
        try {
            JsonNode node = objectMapper.readTree(rawMessage);
            if (!node.isObject()) {
                return false;
            }
            for (String field : REQUIRED_FIELDS) {
                if (!node.has(field)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public ParsedShipmentEvent parse(String rawMessage) {
        try {
            JsonNode node = objectMapper.readTree(rawMessage);

            EventType eventType = EventTypeMapper.fromRawStatus(node.get("status").asText());
            String referenceNumber = node.get("reference").asText();
            String location = node.hasNonNull("location") ? node.get("location").asText() : null;
            Instant occurredAt = Instant.parse(node.get("timestamp").asText());

            return new ParsedShipmentEvent(eventType, referenceNumber, location, occurredAt);
        } catch (AdapterParseException e) {
            throw e;
        } catch (Exception e) {
            throw new AdapterParseException("JsonProtocolAdapter failed to parse message", e);
        }
    }
}
