package com.traverse.protocoladapter.adapter.impl;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvProtocolAdapterTest {

    private CsvProtocolAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new CsvProtocolAdapter();
    }

    @Test
    void reportsItsFormatAsCsv() {
        assertThat(adapter.format()).isEqualTo(SourceFormat.CSV);
    }

    @Test
    void supportsAHeaderAndSingleDataLineWithAllColumns() {
        String raw = "status,reference,location,timestamp\nDELIVERED,SHP-123,Lelystad,2026-08-12T10:00:00Z";

        assertThat(adapter.supports(raw)).isTrue();
    }

    @Test
    void supportsAMessageWithoutTheOptionalLocationColumn() {
        String raw = "status,reference,timestamp\nDELIVERED,SHP-123,2026-08-12T10:00:00Z";

        assertThat(adapter.supports(raw)).isTrue();
    }

    @Test
    void headerMatchingIsCaseInsensitive() {
        String raw = "Status,Reference,Timestamp\nDELIVERED,SHP-123,2026-08-12T10:00:00Z";

        assertThat(adapter.supports(raw)).isTrue();
    }

    @Test
    void doesNotSupportAMessageMissingARequiredColumn() {
        String raw = "status,timestamp\nDELIVERED,2026-08-12T10:00:00Z";

        assertThat(adapter.supports(raw)).isFalse();
    }

    @Test
    void doesNotSupportASingleLineMessage() {
        assertThat(adapter.supports("status,reference,timestamp")).isFalse();
    }

    @Test
    void doesNotSupportMultipleDataLines() {
        String raw = """
                status,reference,timestamp
                DELIVERED,SHP-123,2026-08-12T10:00:00Z
                PICKUP,SHP-124,2026-08-12T11:00:00Z""";

        assertThat(adapter.supports(raw)).isFalse();
    }

    @Test
    void doesNotSupportMismatchedColumnCounts() {
        String raw = "status,reference,timestamp\nDELIVERED,SHP-123";

        assertThat(adapter.supports(raw)).isFalse();
    }

    @Test
    void parsesAFullRowIntoTheCanonicalShape() {
        String raw = "status,reference,location,timestamp\npicked-up,SHP-123,Lelystad,2026-08-12T10:00:00Z";

        ParsedShipmentEvent parsed = adapter.parse(raw);

        assertThat(parsed).isEqualTo(new ParsedShipmentEvent(
                EventType.PICKUP, "SHP-123", "Lelystad", Instant.parse("2026-08-12T10:00:00Z")));
    }

    @Test
    void parsesARowWithoutLocationAsNullLocation() {
        String raw = "status,reference,timestamp\nDELIVERED,SHP-123,2026-08-12T10:00:00Z";

        ParsedShipmentEvent parsed = adapter.parse(raw);

        assertThat(parsed.location()).isNull();
    }

    @Test
    void trimsWhitespaceAroundValues() {
        String raw = "status, reference, timestamp\n DELIVERED , SHP-123 , 2026-08-12T10:00:00Z ";

        ParsedShipmentEvent parsed = adapter.parse(raw);

        assertThat(parsed.referenceNumber()).isEqualTo("SHP-123");
    }

    @Test
    void rejectsAnUnknownStatusValue() {
        String raw = "status,reference,timestamp\nCANCELLED,SHP-123,2026-08-12T10:00:00Z";

        assertThatThrownBy(() -> adapter.parse(raw))
                .isInstanceOf(AdapterParseException.class)
                .hasMessageContaining("CANCELLED");
    }

    @Test
    void wrapsAnUnparseableTimestampInAnAdapterParseException() {
        String raw = "status,reference,timestamp\nDELIVERED,SHP-123,not-a-timestamp";

        assertThatThrownBy(() -> adapter.parse(raw))
                .isInstanceOf(AdapterParseException.class);
    }
}
