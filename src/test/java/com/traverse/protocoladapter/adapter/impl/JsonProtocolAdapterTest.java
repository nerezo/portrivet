package com.traverse.protocoladapter.adapter.impl;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonProtocolAdapterTest {

    private JsonProtocolAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new JsonProtocolAdapter(new JsonMapper());
    }

    @Test
    void reportsItsFormatAsJson() {
        assertThat(adapter.format()).isEqualTo(SourceFormat.JSON);
    }

    @Test
    void supportsAMessageWithAllRequiredFields() {
        String raw = """
                {"status": "DELIVERED", "reference": "SHP-123", "location": "Lelystad", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        assertThat(adapter.supports(raw)).isTrue();
    }

    @Test
    void supportsAMessageWithoutTheOptionalLocationField() {
        String raw = """
                {"status": "DELIVERED", "reference": "SHP-123", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        assertThat(adapter.supports(raw)).isTrue();
    }

    @Test
    void doesNotSupportAMessageMissingARequiredField() {
        String raw = """
                {"status": "DELIVERED", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        assertThat(adapter.supports(raw)).isFalse();
    }

    @Test
    void doesNotSupportInvalidJson() {
        assertThat(adapter.supports("not json")).isFalse();
    }

    @Test
    void doesNotSupportANonObjectJsonMessage() {
        assertThat(adapter.supports("[1, 2, 3]")).isFalse();
    }

    @Test
    void parsesAFullMessageIntoTheCanonicalShape() {
        String raw = """
                {"status": "picked-up", "reference": "SHP-123", "location": "Lelystad", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        ParsedShipmentEvent parsed = adapter.parse(raw);

        assertThat(parsed).isEqualTo(new ParsedShipmentEvent(
                EventType.PICKUP, "SHP-123", "Lelystad", Instant.parse("2026-08-12T10:00:00Z")));
    }

    @Test
    void parsesAMessageWithoutLocationAsNullLocation() {
        String raw = """
                {"status": "DELIVERED", "reference": "SHP-123", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        ParsedShipmentEvent parsed = adapter.parse(raw);

        assertThat(parsed.location()).isNull();
    }

    @Test
    void rejectsAnUnknownStatusValue() {
        String raw = """
                {"status": "CANCELLED", "reference": "SHP-123", "timestamp": "2026-08-12T10:00:00Z"}
                """;

        assertThatThrownBy(() -> adapter.parse(raw))
                .isInstanceOf(AdapterParseException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void wrapsAnUnparseableTimestampInAnAdapterParseException() {
        String raw = """
                {"status": "DELIVERED", "reference": "SHP-123", "timestamp": "not-a-timestamp"}
                """;

        assertThatThrownBy(() -> adapter.parse(raw))
                .isInstanceOf(AdapterParseException.class);
    }
}
