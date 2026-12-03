package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MappingRuleApplierTest {

    private MappingRuleApplier applier;
    private Partner partner;

    @BeforeEach
    void setUp() {
        applier = new MappingRuleApplier(new JsonMapper());
        partner = new Partner("AMEX", "Amex Logistics");
    }

    private MappingRule ruleWithMapping(Map<String, String> fieldMapping) {
        return new MappingRule(partner, SourceFormat.JSON, "fingerprint", fieldMapping, ProposedBy.AGENT);
    }

    @Test
    void appliesAFullFieldMappingToTheRawMessage() {
        MappingRule rule = ruleWithMapping(Map.of(
                "eventType", "event",
                "referenceNumber", "shipmentId",
                "occurredAt", "eventTime",
                "location", "city"));
        String raw = """
                {"event": "delivered", "shipmentId": "ORD-9981", "city": "Almere", "eventTime": "2026-08-12T10:00:00Z"}
                """;

        ParsedShipmentEvent parsed = applier.apply(rule, raw);

        assertThat(parsed).isEqualTo(new ParsedShipmentEvent(
                EventType.DELIVERED, "ORD-9981", "Almere", Instant.parse("2026-08-12T10:00:00Z")));
    }

    @Test
    void leavesLocationNullWhenTheMappingHasNoLocationKey() {
        MappingRule rule = ruleWithMapping(Map.of(
                "eventType", "event",
                "referenceNumber", "shipmentId",
                "occurredAt", "eventTime"));
        String raw = """
                {"event": "delivered", "shipmentId": "ORD-9981", "eventTime": "2026-08-12T10:00:00Z"}
                """;

        ParsedShipmentEvent parsed = applier.apply(rule, raw);

        assertThat(parsed.location()).isNull();
    }

    @Test
    void rejectsARuleMissingASourceKeyForARequiredField() {
        MappingRule rule = ruleWithMapping(Map.of(
                "eventType", "event",
                "occurredAt", "eventTime"));
        String raw = """
                {"event": "delivered", "shipmentId": "ORD-9981", "eventTime": "2026-08-12T10:00:00Z"}
                """;

        assertThatThrownBy(() -> applier.apply(rule, raw))
                .isInstanceOf(AdapterParseException.class)
                .hasMessageContaining("referenceNumber");
    }

    @Test
    void rejectsWhenTheMappedKeyIsAbsentFromTheMessage() {
        MappingRule rule = ruleWithMapping(Map.of(
                "eventType", "event",
                "referenceNumber", "shipmentId",
                "occurredAt", "eventTime"));
        String raw = """
                {"event": "delivered", "shipmentId": "ORD-9981"}
                """;

        assertThatThrownBy(() -> applier.apply(rule, raw))
                .isInstanceOf(AdapterParseException.class)
                .hasMessageContaining("eventTime");
    }

    @Test
    void wrapsAnUnparseableTimestampInAnAdapterParseException() {
        MappingRule rule = ruleWithMapping(Map.of(
                "eventType", "event",
                "referenceNumber", "shipmentId",
                "occurredAt", "eventTime"));
        String raw = """
                {"event": "delivered", "shipmentId": "ORD-9981", "eventTime": "not-a-timestamp"}
                """;

        assertThatThrownBy(() -> applier.apply(rule, raw))
                .isInstanceOf(AdapterParseException.class);
    }
}
