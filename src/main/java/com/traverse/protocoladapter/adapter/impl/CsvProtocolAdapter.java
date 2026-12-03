package com.traverse.protocoladapter.adapter.impl;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.adapter.EventTypeMapper;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.adapter.ProtocolAdapter;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Handles a simple, known single-record CSV shape: a header line followed by
 * exactly one data line, e.g.
 * <pre>
 * status,reference,location,timestamp
 * DELIVERED,SHP-123,Lelystad,2026-08-12T10:00:00Z
 * </pre>
 *
 * This is the CSV counterpart to {@link JsonProtocolAdapter}: the one CSV
 * shape we hand-support deterministically. A CSV message with an unrecognized
 * header set, or any other format entirely, falls through to the
 * agent-assisted mapping flow (which today only proposes mappings for JSON -
 * see MappingRuleService).
 */
@Component
public class CsvProtocolAdapter implements ProtocolAdapter {

    private static final String[] REQUIRED_COLUMNS = {"status", "reference", "timestamp"};

    @Override
    public SourceFormat format() {
        return SourceFormat.CSV;
    }

    @Override
    public boolean supports(String rawMessage) {
        try {
            Map<String, String> row = parseSingleRow(rawMessage);
            for (String column : REQUIRED_COLUMNS) {
                if (!row.containsKey(column)) {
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
            Map<String, String> row = parseSingleRow(rawMessage);

            EventType eventType = EventTypeMapper.fromRawStatus(requireColumn(row, "status"));
            String referenceNumber = requireColumn(row, "reference");
            String location = row.get("location");
            if (location != null && location.isBlank()) {
                location = null;
            }
            Instant occurredAt = Instant.parse(requireColumn(row, "timestamp"));

            return new ParsedShipmentEvent(eventType, referenceNumber, location, occurredAt);
        } catch (AdapterParseException e) {
            throw e;
        } catch (Exception e) {
            throw new AdapterParseException("CsvProtocolAdapter failed to parse message", e);
        }
    }

    /**
     * Splits the message into a header row and a single data row, keyed by
     * lower-cased column name. Deliberately simple: no quoted-field support,
     * matching this adapter's "one fixed shape" scope.
     */
    private Map<String, String> parseSingleRow(String rawMessage) {
        List<String> lines = rawMessage.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
        if (lines.size() != 2) {
            throw new AdapterParseException("Expected a CSV header line followed by exactly one data line");
        }

        String[] headers = splitLine(lines.get(0));
        String[] values = splitLine(lines.get(1));
        if (headers.length != values.length) {
            throw new AdapterParseException("CSV header/value column count mismatch");
        }

        Map<String, String> row = new LinkedHashMap<>();
        for (int i = 0; i < headers.length; i++) {
            row.put(headers[i].toLowerCase(Locale.ROOT), values[i]);
        }
        return row;
    }

    private String[] splitLine(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].strip();
        }
        return parts;
    }

    private String requireColumn(Map<String, String> row, String column) {
        String value = row.get(column);
        if (value == null || value.isBlank()) {
            throw new AdapterParseException("CSV message is missing expected column: " + column);
        }
        return value;
    }
}
