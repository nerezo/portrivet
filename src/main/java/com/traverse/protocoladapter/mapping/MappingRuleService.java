package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import com.traverse.protocoladapter.repository.MappingRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Orchestrates the agent-assisted mapping flow: find an existing MappingRule
 * for this (partner, message shape), or ask the agent to propose one.
 *
 * Guardrail: the agent is invoked at most once per (partner, message shape).
 * Once a MappingRule row exists - PROPOSED, APPROVED, or REJECTED - it is
 * reused as-is; we never call the agent again for that fingerprint.
 */
@Service
@Transactional
public class MappingRuleService {

    private static final Set<String> REQUIRED_CANONICAL_FIELDS = Set.of("eventType", "referenceNumber", "occurredAt");

    private final MappingRuleRepository mappingRuleRepository;
    private final MessageFingerprintService fingerprintService;
    private final MappingProposalAgent mappingProposalAgent;

    public MappingRuleService(MappingRuleRepository mappingRuleRepository,
                               MessageFingerprintService fingerprintService,
                               MappingProposalAgent mappingProposalAgent) {
        this.mappingRuleRepository = mappingRuleRepository;
        this.fingerprintService = fingerprintService;
        this.mappingProposalAgent = mappingProposalAgent;
    }

    /**
     * Runs in its own transaction (REQUIRES_NEW), independent of the caller's.
     * IngestionService throws MappingPendingApprovalException/MappingRejectedException
     * right after calling this to short-circuit the ingest - if this ran in that
     * same transaction, the exception's rollback would silently undo the
     * MappingRule INSERT we just made.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MappingRule getOrProposeMapping(Partner partner, String rawMessage) {
        String fingerprint = fingerprintService.fingerprint(rawMessage);
        return mappingRuleRepository.findByPartnerAndMessageFingerprint(partner, fingerprint)
                .orElseGet(() -> proposeNewMapping(partner, fingerprint, rawMessage));
    }

    public MappingRule approve(UUID mappingRuleId) {
        MappingRule rule = getOrThrow(mappingRuleId);
        rule.approve();
        return rule;
    }

    public MappingRule reject(UUID mappingRuleId) {
        MappingRule rule = getOrThrow(mappingRuleId);
        rule.reject();
        return rule;
    }

    private MappingRule proposeNewMapping(Partner partner, String fingerprint, String rawMessage) {
        FieldMappingProposal proposal = mappingProposalAgent.propose(rawMessage);
        validate(proposal);
        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, fingerprint, proposal.fieldMapping(), ProposedBy.AGENT);
        return mappingRuleRepository.save(rule);
    }

    private void validate(FieldMappingProposal proposal) {
        Map<String, String> fieldMapping = proposal.fieldMapping();
        if (fieldMapping == null) {
            throw new MappingProposalInvalidException("Agent returned no field mapping");
        }
        for (String required : REQUIRED_CANONICAL_FIELDS) {
            String sourceKey = fieldMapping.get(required);
            if (sourceKey == null || sourceKey.isBlank()) {
                throw new MappingProposalInvalidException(
                        "Agent's field mapping proposal is missing required canonical field: " + required);
            }
        }
    }

    private MappingRule getOrThrow(UUID mappingRuleId) {
        return mappingRuleRepository.findById(mappingRuleId)
                .orElseThrow(() -> new MappingRuleNotFoundException(mappingRuleId));
    }
}
