package com.traverse.protocoladapter.adapter;

import com.traverse.protocoladapter.domain.enums.EventType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventTypeMapperTest {

    @ParameterizedTest
    @CsvSource({
            "PICKUP, PICKUP",
            "picked-up, PICKUP",
            "Picked Up, PICKUP",
            "IN_TRANSIT, IN_TRANSIT",
            "transit, IN_TRANSIT",
            "DELIVERED, DELIVERED",
            "delivery, DELIVERED",
            "EXCEPTION, EXCEPTION",
            "failed, EXCEPTION",
            "delayed, EXCEPTION"
    })
    void mapsKnownRawStatusesCaseAndSeparatorInsensitively(String raw, EventType expected) {
        assertThat(EventTypeMapper.fromRawStatus(raw)).isEqualTo(expected);
    }

    @Test
    void rejectsUnknownStatus() {
        assertThatThrownBy(() -> EventTypeMapper.fromRawStatus("cancelled"))
                .isInstanceOf(AdapterParseException.class)
                .hasMessageContaining("cancelled");
    }
}
