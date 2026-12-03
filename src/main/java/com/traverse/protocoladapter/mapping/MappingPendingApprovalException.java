package com.traverse.protocoladapter.mapping;

import java.util.UUID;

/**
 * Thrown when a message matches a MappingRule that a human has not yet
 * reviewed. Surfaced to the caller as 202 Accepted with the mappingRuleId so
 * they know what to approve.
 */
public class MappingPendingApprovalException extends RuntimeException {

    private final UUID mappingRuleId;

    public MappingPendingApprovalException(UUID mappingRuleId) {
        super("Mapping rule proposal is pending human approval: " + mappingRuleId);
        this.mappingRuleId = mappingRuleId;
    }

    public UUID getMappingRuleId() {
        return mappingRuleId;
    }
}
