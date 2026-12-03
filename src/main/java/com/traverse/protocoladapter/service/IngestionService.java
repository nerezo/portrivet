package com.traverse.protocoladapter.service;

import com.traverse.protocoladapter.adapter.AdapterRegistry;
import com.traverse.protocoladapter.adapter.ParsedShipmentEvent;
import com.traverse.protocoladapter.adapter.ProtocolAdapter;
import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import com.traverse.protocoladapter.mapping.MappingPendingApprovalException;
import com.traverse.protocoladapter.mapping.MappingRejectedException;
import com.traverse.protocoladapter.mapping.MappingRuleApplier;
import com.traverse.protocoladapter.mapping.MappingRuleService;
import com.traverse.protocoladapter.repository.PartnerRepository;
import com.traverse.protocoladapter.repository.ShipmentEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class IngestionService {

    private final AdapterRegistry adapterRegistry;
    private final PartnerRepository partnerRepository;
    private final ShipmentEventRepository shipmentEventRepository;
    private final MappingRuleService mappingRuleService;
    private final MappingRuleApplier mappingRuleApplier;

    public IngestionService(AdapterRegistry adapterRegistry,
                             PartnerRepository partnerRepository,
                             ShipmentEventRepository shipmentEventRepository,
                             MappingRuleService mappingRuleService,
                             MappingRuleApplier mappingRuleApplier) {
        this.adapterRegistry = adapterRegistry;
        this.partnerRepository = partnerRepository;
        this.shipmentEventRepository = shipmentEventRepository;
        this.mappingRuleService = mappingRuleService;
        this.mappingRuleApplier = mappingRuleApplier;
    }

    @Transactional
    public ShipmentEvent ingest(String partnerCode, String rawMessage) {
        Partner partner = partnerRepository.findByCode(partnerCode)
                .orElseThrow(() -> new PartnerNotFoundException(partnerCode));

        Optional<ProtocolAdapter> adapter = adapterRegistry.findAdapterFor(rawMessage);
        if (adapter.isPresent()) {
            ParsedShipmentEvent parsed = adapter.get().parse(rawMessage);
            return persist(partner, parsed, adapter.get().format(), null, rawMessage);
        }

        return ingestViaMappingRule(partner, rawMessage);
    }

    private ShipmentEvent ingestViaMappingRule(Partner partner, String rawMessage) {
        MappingRule rule = mappingRuleService.getOrProposeMapping(partner, rawMessage);

        switch (rule.getStatus()) {
            case APPROVED -> {
                ParsedShipmentEvent parsed = mappingRuleApplier.apply(rule, rawMessage);
                return persist(partner, parsed, rule.getSourceFormat(), rule, rawMessage);
            }
            case PROPOSED -> throw new MappingPendingApprovalException(rule.getId());
            case REJECTED -> throw new MappingRejectedException(rule.getId());
        }
        throw new IllegalStateException("Unhandled mapping rule status: " + rule.getStatus());
    }

    private ShipmentEvent persist(Partner partner, ParsedShipmentEvent parsed, SourceFormat sourceFormat,
                                   MappingRule mappingRule, String rawMessage) {
        ShipmentEvent event = new ShipmentEvent(
                partner,
                parsed.eventType(),
                parsed.referenceNumber(),
                parsed.location(),
                parsed.occurredAt(),
                sourceFormat,
                mappingRule,
                rawMessage
        );
        return shipmentEventRepository.save(event);
    }
}
