package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.EventTypeMapper;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.enums.EventType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;

/**
 * Applies an already-approved {@link MappingRule}'s field_mapping to a raw
 * message, deterministically producing a {@link ParsedShipmentEvent}. No
 * agent involvement here - this is what lets a resolved message shape be
 * ingested without going back to the LLM.
 */
@Component
public class MappingRuleApplier {

    private final ObjectMapper objectMapper;

    public MappingRuleApplier(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ParsedShipmentEvent apply(MappingRule rule, String rawMessage) {
        try {
            JsonNode node = objectMapper.readTree(rawMessage);
            Map<String, String> fieldMapping = rule.getFieldMapping();

            EventType eventType = EventTypeMapper.fromRawStatus(
                    requireText(node, requireMapping(fieldMapping, "eventType")));
            String referenceNumber = requireText(node, requireMapping(fieldMapping, "referenceNumber"));
            Instant occurredAt = Instant.parse(requireText(node, requireMapping(fieldMapping, "occurredAt")));

            String locationKey = fieldMapping.get("location");
            String location = locationKey != null && node.hasNonNull(locationKey)
                    ? node.get(locationKey).asText()
                    : null;

            return new ParsedShipmentEvent(eventType, referenceNumber, location, occurredAt);
        } catch (AdapterParseException e) {
            throw e;
        } catch (Exception e) {
            throw new AdapterParseException("Failed to apply mapping rule " + rule.getId() + " to message", e);
        }
    }

    private String requireMapping(Map<String, String> fieldMapping, String canonicalField) {
        String key = fieldMapping.get(canonicalField);
        if (key == null || key.isBlank()) {
            throw new AdapterParseException("Mapping rule is missing a source key for required field: " + canonicalField);
        }
        return key;
    }

    private String requireText(JsonNode node, String key) {
        if (!node.hasNonNull(key)) {
            throw new AdapterParseException("Message is missing expected field: " + key);
        }
        return node.get(key).asText();
    }
}
