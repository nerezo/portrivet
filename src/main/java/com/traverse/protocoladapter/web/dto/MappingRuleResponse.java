package com.traverse.protocoladapter.web.dto;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record MappingRuleResponse(
        UUID id,
        String partnerCode,
        SourceFormat sourceFormat,
        String messageFingerprint,
        Map<String, String> fieldMapping,
        MappingRuleStatus status,
        ProposedBy proposedBy,
        Instant approvedAt
) {
    public static MappingRuleResponse from(MappingRule rule) {
        return new MappingRuleResponse(
                rule.getId(),
                rule.getPartner().getCode(),
                rule.getSourceFormat(),
                rule.getMessageFingerprint(),
                rule.getFieldMapping(),
                rule.getStatus(),
                rule.getProposedBy(),
                rule.getApprovedAt()
        );
    }
}
