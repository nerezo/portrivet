package com.traverse.protocoladapter.mcp;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import com.traverse.protocoladapter.mapping.MappingRuleService;
import com.traverse.protocoladapter.repository.MappingRuleRepository;
import com.traverse.protocoladapter.web.dto.MappingRuleResponse;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * MCP-facing wrapper around mapping rule review, mirroring
 * {@code GET /api/mapping-rules} and its approve/reject endpoints - this is
 * what lets the agent (or a human through an MCP client like Claude Desktop)
 * inspect and act on its own pending proposals directly.
 */
@Component
public class MappingRuleTools {

    private final MappingRuleRepository mappingRuleRepository;
    private final MappingRuleService mappingRuleService;

    public MappingRuleTools(MappingRuleRepository mappingRuleRepository, MappingRuleService mappingRuleService) {
        this.mappingRuleRepository = mappingRuleRepository;
        this.mappingRuleService = mappingRuleService;
    }

    @McpTool(name = "list_mapping_rules", description = "List agent-proposed field mapping rules. Filter by "
            + "status (PROPOSED, APPROVED, REJECTED) or omit to list all.")
    @Transactional(readOnly = true)
    public List<MappingRuleResponse> listMappingRules(
            @McpToolParam(description = "PROPOSED, APPROVED, or REJECTED. Omit to list all.", required = false) String status) {
        List<MappingRule> rules = status == null
                ? mappingRuleRepository.findAll()
                : mappingRuleRepository.findByStatus(MappingRuleStatus.valueOf(status.trim().toUpperCase()));
        return rules.stream().map(MappingRuleResponse::from).toList();
    }

    @McpTool(name = "approve_mapping_rule", description = "Approve a proposed mapping rule so future messages "
            + "with the same shape are ingested automatically, without asking the agent again.")
    public MappingRuleResponse approveMappingRule(
            @McpToolParam(description = "UUID of the mapping rule to approve", required = true) String mappingRuleId) {
        return MappingRuleResponse.from(mappingRuleService.approve(UUID.fromString(mappingRuleId)));
    }

    @McpTool(name = "reject_mapping_rule", description = "Reject a proposed mapping rule.")
    public MappingRuleResponse rejectMappingRule(
            @McpToolParam(description = "UUID of the mapping rule to reject", required = true) String mappingRuleId) {
        return MappingRuleResponse.from(mappingRuleService.reject(UUID.fromString(mappingRuleId)));
    }
}
