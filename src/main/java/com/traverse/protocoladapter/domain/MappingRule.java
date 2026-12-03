package com.traverse.protocoladapter.domain;

import com.traverse.protocoladapter.domain.enums.MappingRuleStatus;
import com.traverse.protocoladapter.domain.enums.ProposedBy;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "mapping_rules")
public class MappingRule extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_format", nullable = false, length = 32)
    private SourceFormat sourceFormat;

    @Column(name = "message_fingerprint", nullable = false, length = 128)
    private String messageFingerprint;

    // canonical field name -> source path/expression, e.g. {"eventType": "$.status", "referenceNumber": "$.ref"}
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "field_mapping", nullable = false)
    private Map<String, String> fieldMapping;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MappingRuleStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "proposed_by", nullable = false, length = 32)
    private ProposedBy proposedBy;

    @Column(name = "approved_at")
    private Instant approvedAt;

    protected MappingRule() {
        // JPA
    }

    public MappingRule(Partner partner, SourceFormat sourceFormat, String messageFingerprint,
                        Map<String, String> fieldMapping, ProposedBy proposedBy) {
        this.partner = partner;
        this.sourceFormat = sourceFormat;
        this.messageFingerprint = messageFingerprint;
        this.fieldMapping = fieldMapping;
        this.proposedBy = proposedBy;
        this.status = MappingRuleStatus.PROPOSED;
    }

    public void approve() {
        this.status = MappingRuleStatus.APPROVED;
        this.approvedAt = Instant.now();
    }

    public void reject() {
        this.status = MappingRuleStatus.REJECTED;
    }

    public Partner getPartner() {
        return partner;
    }

    public SourceFormat getSourceFormat() {
        return sourceFormat;
    }

    public String getMessageFingerprint() {
        return messageFingerprint;
    }

    public Map<String, String> getFieldMapping() {
        return fieldMapping;
    }

    public MappingRuleStatus getStatus() {
        return status;
    }

    public ProposedBy getProposedBy() {
        return proposedBy;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }
}
