package com.traverse.protocoladapter.mapping;

import java.util.UUID;

public class MappingRuleNotFoundException extends RuntimeException {

    public MappingRuleNotFoundException(UUID mappingRuleId) {
        super("Mapping rule not found: " + mappingRuleId);
    }
}
