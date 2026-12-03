package com.traverse.protocoladapter.service;

import com.traverse.protocoladapter.adapter.AdapterRegistry;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.adapter.ProtocolAdapter;
import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import com.traverse.protocoladapter.mapping.MappingPendingApprovalException;
import com.traverse.protocoladapter.mapping.MappingRejectedException;
import com.traverse.protocoladapter.mapping.MappingRuleApplier;
import com.traverse.protocoladapter.mapping.MappingRuleService;
import com.traverse.protocoladapter.repository.PartnerRepository;
import com.traverse.protocoladapter.repository.ShipmentEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngestionServiceTest {

    @Mock
    private AdapterRegistry adapterRegistry;
    @Mock
    private PartnerRepository partnerRepository;
    @Mock
    private ShipmentEventRepository shipmentEventRepository;
    @Mock
    private MappingRuleService mappingRuleService;
    @Mock
    private MappingRuleApplier mappingRuleApplier;
    @Mock
    private ProtocolAdapter adapter;

    private IngestionService ingestionService;
    private Partner partner;

    @BeforeEach
    void setUp() {
        ingestionService = new IngestionService(adapterRegistry, partnerRepository, shipmentEventRepository,
                mappingRuleService, mappingRuleApplier);
        partner = new Partner("AMEX", "Amex Logistics");
    }

    @Test
    void throwsWhenThePartnerIsUnknown() {
        when(partnerRepository.findByCode("UNKNOWN")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ingestionService.ingest("UNKNOWN", "raw"))
                .isInstanceOf(PartnerNotFoundException.class);

        verifyNoInteractions(adapterRegistry, mappingRuleService, mappingRuleApplier, shipmentEventRepository);
    }

    @Test
    void usesTheDeterministicAdapterWhenOneMatches() {
        when(partnerRepository.findByCode("AMEX")).thenReturn(Optional.of(partner));
        ParsedShipmentEvent parsed = new ParsedShipmentEvent(
                EventType.DELIVERED, "SHP-123", "Lelystad", Instant.parse("2026-08-12T10:00:00Z"));
        when(adapterRegistry.findAdapterFor("raw")).thenReturn(Optional.of(adapter));
        when(adapter.parse("raw")).thenReturn(parsed);
        when(adapter.format()).thenReturn(SourceFormat.JSON);
        when(shipmentEventRepository.save(org.mockito.ArgumentMatchers.any(ShipmentEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShipmentEvent saved = ingestionService.ingest("AMEX", "raw");

        assertThat(saved.getEventType()).isEqualTo(EventType.DELIVERED);
        assertThat(saved.getReferenceNumber()).isEqualTo("SHP-123");
        assertThat(saved.getSourceFormat()).isEqualTo(SourceFormat.JSON);
        assertThat(saved.getMappingRule()).isNull();
        assertThat(saved.getRawPayload()).isEqualTo("raw");
        verifyNoInteractions(mappingRuleService, mappingRuleApplier);
    }

    @Test
    void fallsBackToMappingRuleWhenNoAdapterMatchesAndAppliesAnApprovedRule() {
        when(partnerRepository.findByCode("AMEX")).thenReturn(Optional.of(partner));
        when(adapterRegistry.findAdapterFor("raw")).thenReturn(Optional.empty());

        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, "fp-1",
                Map.of("eventType", "event", "referenceNumber", "id", "occurredAt", "time"), ProposedBy.AGENT);
        rule.approve();
        when(mappingRuleService.getOrProposeMapping(partner, "raw")).thenReturn(rule);

        ParsedShipmentEvent parsed = new ParsedShipmentEvent(
                EventType.PICKUP, "ORD-1", null, Instant.parse("2026-08-12T10:00:00Z"));
        when(mappingRuleApplier.apply(rule, "raw")).thenReturn(parsed);
        when(shipmentEventRepository.save(org.mockito.ArgumentMatchers.any(ShipmentEvent.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ShipmentEvent saved = ingestionService.ingest("AMEX", "raw");

        assertThat(saved.getEventType()).isEqualTo(EventType.PICKUP);
        assertThat(saved.getMappingRule()).isSameAs(rule);
        assertThat(saved.getSourceFormat()).isEqualTo(SourceFormat.JSON);
    }

    @Test
    void throwsPendingApprovalWhenTheMappingRuleIsStillProposed() {
        when(partnerRepository.findByCode("AMEX")).thenReturn(Optional.of(partner));
        when(adapterRegistry.findAdapterFor("raw")).thenReturn(Optional.empty());

        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, "fp-1", Map.of(), ProposedBy.AGENT);
        when(mappingRuleService.getOrProposeMapping(partner, "raw")).thenReturn(rule);

        assertThatThrownBy(() -> ingestionService.ingest("AMEX", "raw"))
                .isInstanceOf(MappingPendingApprovalException.class);

        verifyNoInteractions(mappingRuleApplier);
        verify(shipmentEventRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void throwsRejectedWhenTheMappingRuleWasRejected() {
        when(partnerRepository.findByCode("AMEX")).thenReturn(Optional.of(partner));
        when(adapterRegistry.findAdapterFor("raw")).thenReturn(Optional.empty());

        MappingRule rule = new MappingRule(partner, SourceFormat.JSON, "fp-1", Map.of(), ProposedBy.AGENT);
        rule.reject();
        when(mappingRuleService.getOrProposeMapping(partner, "raw")).thenReturn(rule);

        assertThatThrownBy(() -> ingestionService.ingest("AMEX", "raw"))
                .isInstanceOf(MappingRejectedException.class);

        verifyNoInteractions(mappingRuleApplier);
        verify(shipmentEventRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
