package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Collectors;

/**
 * Produces a structural fingerprint for a raw message: the SHA-256 hash of
 * its sorted top-level JSON keys. Same partner + same message shape always
 * yields the same fingerprint, regardless of field order or values, which is
 * what lets {@code MappingRuleService} reuse an already-approved (or
 * already-proposed) MappingRule instead of asking the agent again.
 */
@Service
public class MessageFingerprintService {

    private final ObjectMapper objectMapper;

    public MessageFingerprintService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String fingerprint(String rawMessage) {
        JsonNode node;
        try {
            node = objectMapper.readTree(rawMessage);
        } catch (Exception e) {
            throw new AdapterParseException("Message is not valid JSON", e);
        }
        if (!node.isObject()) {
            throw new AdapterParseException("Cannot fingerprint a non-object JSON message");
        }

        String canonicalKeys = node.propertyNames().stream()
                .sorted()
                .collect(Collectors.joining(","));
        return sha256Hex(canonicalKeys);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
