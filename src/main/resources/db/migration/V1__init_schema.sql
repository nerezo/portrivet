CREATE TABLE partners (
    id UUID PRIMARY KEY,
    code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE mapping_rules (
    id UUID PRIMARY KEY,
    partner_id UUID NOT NULL REFERENCES partners(id),
    source_format VARCHAR(32) NOT NULL,
    message_fingerprint VARCHAR(128) NOT NULL,
    field_mapping JSONB NOT NULL,
    status VARCHAR(32) NOT NULL,
    proposed_by VARCHAR(32) NOT NULL,
    approved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX uq_mapping_rules_partner_fingerprint
    ON mapping_rules (partner_id, message_fingerprint);

CREATE TABLE shipment_events (
    id UUID PRIMARY KEY,
    partner_id UUID NOT NULL REFERENCES partners(id),
    event_type VARCHAR(64) NOT NULL,
    reference_number VARCHAR(128) NOT NULL,
    location VARCHAR(255),
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    source_format VARCHAR(32) NOT NULL,
    mapping_rule_id UUID REFERENCES mapping_rules(id),
    raw_payload TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_shipment_events_reference_number ON shipment_events (reference_number);
