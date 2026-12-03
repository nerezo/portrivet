package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessageFingerprintServiceTest {

    private MessageFingerprintService fingerprintService;

    @BeforeEach
    void setUp() {
        fingerprintService = new MessageFingerprintService(new JsonMapper());
    }

    @Test
    void sameTopLevelKeysProduceTheSameFingerprintRegardlessOfOrder() {
        String a = """
                {"event": "delivered", "shipmentId": "ORD-1", "city": "Almere", "eventTime": "2026-08-12T10:00:00Z"}
                """;
        String b = """
                {"eventTime": "2026-08-12T10:00:00Z", "city": "Almere", "event": "delivered", "shipmentId": "ORD-1"}
                """;

        assertThat(fingerprintService.fingerprint(a)).isEqualTo(fingerprintService.fingerprint(b));
    }

    @Test
    void sameKeysWithDifferentValuesProduceTheSameFingerprint() {
        String a = """
                {"event": "delivered", "shipmentId": "ORD-1"}
                """;
        String b = """
                {"event": "picked-up", "shipmentId": "ORD-9999"}
                """;

        assertThat(fingerprintService.fingerprint(a)).isEqualTo(fingerprintService.fingerprint(b));
    }

    @Test
    void differentTopLevelKeysProduceDifferentFingerprints() {
        String a = """
                {"event": "delivered", "shipmentId": "ORD-1"}
                """;
        String b = """
                {"status": "delivered", "reference": "ORD-1"}
                """;

        assertThat(fingerprintService.fingerprint(a)).isNotEqualTo(fingerprintService.fingerprint(b));
    }

    @Test
    void rejectsInvalidJson() {
        assertThatThrownBy(() -> fingerprintService.fingerprint("not json"))
                .isInstanceOf(AdapterParseException.class);
    }

    @Test
    void rejectsNonObjectJson() {
        assertThatThrownBy(() -> fingerprintService.fingerprint("[1, 2, 3]"))
                .isInstanceOf(AdapterParseException.class);
    }
}
