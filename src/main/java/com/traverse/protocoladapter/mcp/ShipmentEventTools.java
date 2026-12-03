package com.traverse.protocoladapter.mcp;

import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.repository.PartnerRepository;
import com.traverse.protocoladapter.repository.ShipmentEventRepository;
import com.traverse.protocoladapter.service.PartnerNotFoundException;
import com.traverse.protocoladapter.web.dto.ShipmentEventResponse;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * New capability that has no REST equivalent: let an MCP client query what
 * has already been ingested for a partner, instead of only being able to
 * submit new messages.
 */
@Component
public class ShipmentEventTools {

    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 200;

    private final PartnerRepository partnerRepository;
    private final ShipmentEventRepository shipmentEventRepository;

    public ShipmentEventTools(PartnerRepository partnerRepository, ShipmentEventRepository shipmentEventRepository) {
        this.partnerRepository = partnerRepository;
        this.shipmentEventRepository = shipmentEventRepository;
    }

    @McpTool(name = "list_partner_shipment_events", description = "List a partner's most recently ingested "
            + "shipment events, most recent first.")
    @Transactional(readOnly = true)
    public List<ShipmentEventResponse> listPartnerShipmentEvents(
            @McpToolParam(description = "Partner code, e.g. AMEX", required = true) String partnerCode,
            @McpToolParam(description = "Max number of events to return (default 20, max 200)", required = false) Integer limit) {
        Partner partner = partnerRepository.findByCode(partnerCode)
                .orElseThrow(() -> new PartnerNotFoundException(partnerCode));
        return shipmentEventRepository
                .findByPartnerOrderByOccurredAtDesc(partner, PageRequest.of(0, clampLimit(limit)))
                .stream()
                .map(ShipmentEventResponse::from)
                .toList();
    }

    private int clampLimit(Integer requested) {
        if (requested == null || requested <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(requested, MAX_LIMIT);
    }
}
