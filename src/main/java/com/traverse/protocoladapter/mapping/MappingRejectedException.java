package com.traverse.protocoladapter.mapping;

import java.util.UUID;

/**
 * Thrown when a message matches a MappingRule a human has already rejected.
 */
public class MappingRejectedException extends RuntimeException {

    private final UUID mappingRuleId;

    public MappingRejectedException(UUID mappingRuleId) {
        super("Mapping rule proposal was rejected: " + mappingRuleId);
        this.mappingRuleId = mappingRuleId;
    }

    public UUID getMappingRuleId() {
        return mappingRuleId;
    }
}
