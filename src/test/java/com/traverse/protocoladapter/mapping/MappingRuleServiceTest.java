package com.traverse.protocoladapter.mapping;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import com.traverse.protocoladapter.repository.MappingRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MappingRuleServiceTest {

    @Mock
    private MappingRuleRepository mappingRuleRepository;

    @Mock
    private MessageFingerprintService fingerprintService;

    @Mock
    private MappingProposalAgent mappingProposalAgent;

    private MappingRuleService service;
    private Partner partner;

    @BeforeEach
    void setUp() {
        service = new MappingRuleService(mappingRuleRepository, fingerprintService, mappingProposalAgent);
        partner = new Partner("AMEX", "Amex Logistics");
    }

    @Test
    void reusesAnExistingRuleWithoutCallingTheAgent() {
        when(fingerprintService.fingerprint("raw")).thenReturn("fp-1");
        MappingRule existing = new MappingRule(partner, SourceFormat.JSON, "fp-1",
                Map.of("eventType", "event", "referenceNumber", "id", "occurredAt", "time"), ProposedBy.AGENT);
        when(mappingRuleRepository.findByPartnerAndMessageFingerprint(partner, "fp-1"))
                .thenReturn(Optional.of(existing));

        MappingRule result = service.getOrProposeMapping(partner, "raw");

        assertThat(result).isSameAs(existing);
        verifyNoInteractions(mappingProposalAgent);
    }

    @Test
    void proposesAndSavesANewRuleWhenNoneExistsForThisFingerprint() {
        when(fingerprintService.fingerprint("raw")).thenReturn("fp-new");
        when(mappingRuleRepository.findByPartnerAndMessageFingerprint(partner, "fp-new"))
                .thenReturn(Optional.empty());
        Map<String, String> proposedMapping = Map.of(
                "eventType", "event", "referenceNumber", "id", "occurredAt", "time");
        when(mappingProposalAgent.propose("raw"))
                .thenReturn(new FieldMappingProposal(proposedMapping, "because"));
        when(mappingRuleRepository.save(any(MappingRule.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MappingRule result = service.getOrProposeMapping(partner, "raw");

        assertThat(result.getStatus()).isEqualTo(MappingRuleStatus.PROPOSED);
        assertThat(result.getFieldMapping()).isEqualTo(proposedMapping);
        assertThat(result.getMessageFingerprint()).isEqualTo("fp-new");
        assertThat(result.getProposedBy()).isEqualTo(ProposedBy.AGENT);
    }

    @Test
    void rejectsAProposalMissingARequiredCanonicalFieldWithoutSaving() {
        when(fingerprintService.fingerprint("raw")).thenReturn("fp-new");
        when(mappingRuleRepository.findByPartnerAndMessageFingerprint(partner, "fp-new"))
                .thenReturn(Optional.empty());
        when(mappingProposalAgent.propose("raw"))
                .thenReturn(new FieldMappingProposal(Map.of("eventType", "event"), "incomplete"));

        assertThatThrownBy(() -> service.getOrProposeMapping(partner, "raw"))
                .isInstanceOf(MappingProposalInvalidException.class);

        verify(mappingRuleRepository, never()).save(any());
    }

    @Test
    void rejectsAProposalWithNoFieldMappingAtAll() {
        when(fingerprintService.fingerprint("raw")).thenReturn("fp-new");
        when(mappingRuleRepository.findByPartnerAndMessageFingerprint(partner, "fp-new"))
                .thenReturn(Optional.empty());
        when(mappingProposalAgent.propose("raw"))
                .thenReturn(new FieldMappingProposal(null, "nothing"));

        assertThatThrownBy(() -> service.getOrProposeMapping(partner, "raw"))
                .isInstanceOf(MappingProposalInvalidException.class);

        verify(mappingRuleRepository, never()).save(any());
    }

    @Test
    void approveMarksAnExistingRuleAsApproved() {
        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, "fp-1", Map.of(), ProposedBy.AGENT);
        UUID id = UUID.randomUUID();
        when(mappingRuleRepository.findById(id)).thenReturn(Optional.of(rule));

        MappingRule result = service.approve(id);

        assertThat(result.getStatus()).isEqualTo(MappingRuleStatus.APPROVED);
        assertThat(result.getApprovedAt()).isNotNull();
    }

    @Test
    void rejectMarksAnExistingRuleAsRejected() {
        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, "fp-1", Map.of(), ProposedBy.AGENT);
        UUID id = UUID.randomUUID();
        when(mappingRuleRepository.findById(id)).thenReturn(Optional.of(rule));

        MappingRule result = service.reject(id);

        assertThat(result.getStatus()).isEqualTo(MappingRuleStatus.REJECTED);
    }

    @Test
    void approveThrowsWhenTheRuleDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(mappingRuleRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.approve(id))
                .isInstanceOf(MappingRuleNotFoundException.class);
    }

    @Test
    void rejectThrowsWhenTheRuleDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(mappingRuleRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reject(id))
                .isInstanceOf(MappingRuleNotFoundException.class);
    }
}
