package com.traverse.protocoladapter.mcp;

import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.mapping.MappingPendingApprovalException;
import com.traverse.protocoladapter.mapping.MappingRejectedException;
import com.traverse.protocoladapter.service.IngestionService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/**
 * MCP-facing wrapper around {@link IngestionService}. Mirrors
 * {@code POST /api/messages/ingest}, but since a tool call has no HTTP status
 * code, the CREATED/PENDING_APPROVAL/REJECTED outcome is expressed in the
 * returned {@link IngestResult} instead. Other failures (unknown partner,
 * malformed message, invalid agent proposal) are left to propagate - the MCP
 * tool framework converts them into a tool error result on its own.
 */
@Component
public class MessageIngestTools {

    private final IngestionService ingestionService;

    public MessageIngestTools(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @McpTool(name = "ingest_message", description = "Submit a raw partner message for ingestion. Tries a "
            + "deterministic protocol adapter first; if the message shape is unrecognized, an agent-proposed "
            + "mapping rule is created (or reused) and the result reflects whether it's pending human approval.")
    public IngestResult ingestMessage(
            @McpToolParam(description = "The partner's code, e.g. AMEX", required = true) String partnerCode,
            @McpToolParam(description = "The raw message body exactly as the partner sent it", required = true) String rawMessage) {
        try {
            ShipmentEvent event = ingestionService.ingest(partnerCode, rawMessage);
            return IngestResult.created(event);
        } catch (MappingPendingApprovalException e) {
            return IngestResult.pendingApproval(e.getMappingRuleId());
        } catch (MappingRejectedException e) {
            return IngestResult.rejected(e.getMappingRuleId());
        }
    }
}
