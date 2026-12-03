package com.traverse.protocoladapter.domain;

import com.traverse.protocoladapter.domain.enums.EventType;
import com.traverse.protocoladapter.domain.enums.SourceFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "shipment_events")
public class ShipmentEvent extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 64)
    private EventType eventType;

    @Column(name = "reference_number", nullable = false, length = 128)
    private String referenceNumber;

    @Column
    private String location;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_format", nullable = false, length = 32)
    private SourceFormat sourceFormat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mapping_rule_id")
    private MappingRule mappingRule;

    @Lob
    @Column(name = "raw_payload", nullable = false)
    private String rawPayload;

    protected ShipmentEvent() {
        // JPA
    }

    public ShipmentEvent(Partner partner, EventType eventType, String referenceNumber, String location,
                          Instant occurredAt, SourceFormat sourceFormat, MappingRule mappingRule, String rawPayload) {
        this.partner = partner;
        this.eventType = eventType;
        this.referenceNumber = referenceNumber;
        this.location = location;
        this.occurredAt = occurredAt;
        this.sourceFormat = sourceFormat;
        this.mappingRule = mappingRule;
        this.rawPayload = rawPayload;
    }

    public Partner getPartner() {
        return partner;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getLocation() {
        return location;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public SourceFormat getSourceFormat() {
        return sourceFormat;
    }

    public MappingRule getMappingRule() {
        return mappingRule;
    }

    public String getRawPayload() {
        return rawPayload;
    }
}
