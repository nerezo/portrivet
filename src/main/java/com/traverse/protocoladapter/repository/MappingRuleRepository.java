package com.traverse.protocoladapter.repository;

import com.traverse.protocoladapter.domain.MappingRule;
import com.traverse.protocoladapter.domain.Partner;
import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MappingRuleRepository extends JpaRepository<MappingRule, UUID> {

    Optional<MappingRule> findByPartnerAndMessageFingerprint(Partner partner, String messageFingerprint);

    List<MappingRule> findByStatus(MappingRuleStatus status);
}
