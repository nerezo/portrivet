package com.traverse.protocoladapter.web;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import com.traverse.protocoladapter.mapping.MappingRuleService;
import com.traverse.protocoladapter.repository.MappingRuleRepository;
import com.traverse.protocoladapter.web.dto.MappingRuleResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/mapping-rules")
public class MappingRuleController {

    private final MappingRuleRepository mappingRuleRepository;
    private final MappingRuleService mappingRuleService;

    public MappingRuleController(MappingRuleRepository mappingRuleRepository, MappingRuleService mappingRuleService) {
        this.mappingRuleRepository = mappingRuleRepository;
        this.mappingRuleService = mappingRuleService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<MappingRuleResponse> list(@RequestParam(required = false) MappingRuleStatus status) {
        List<MappingRule> rules = status != null
                ? mappingRuleRepository.findByStatus(status)
                : mappingRuleRepository.findAll();
        return rules.stream().map(MappingRuleResponse::from).toList();
    }

    @PostMapping("/{id}/approve")
    public MappingRuleResponse approve(@PathVariable UUID id) {
        return MappingRuleResponse.from(mappingRuleService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public MappingRuleResponse reject(@PathVariable UUID id) {
        return MappingRuleResponse.from(mappingRuleService.reject(id));
    }
}
