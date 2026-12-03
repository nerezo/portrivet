# Phase 2: Agent-Assisted Protocol Mapping

## Goal

When no deterministic `ProtocolAdapter` recognizes a message, let the agent propose a field mapping instead of requiring a new adapter to be written and deployed. Once a human approves that proposal, it's stored as a permanent `MappingRule` and reused deterministically — the agent is never asked about the same message shape twice.

This is the second half of the "the agent only runs when it truly has to" architecture: Phase 1 handles known shapes with zero agent involvement; Phase 2 handles unknown shapes with the *minimum* agent involvement — one proposal per (partner, shape), ever.

## Components

| Class | Responsibility |
|---|---|
| `FieldMappingProposal` | The agent's structured output: `fieldMapping` (canonical field → raw top-level key) + `reasoning` |
| `MessageFingerprintService` | SHA-256 hash of a message's sorted top-level JSON keys. Same partner + same shape → same fingerprint, regardless of field order or values |
| `MappingProposalAgent` | Calls `ChatClient.entity(FieldMappingProposal.class)` — structured output, not free text, so the result is directly usable |
| `MappingRuleApplier` | Deterministically applies an already-approved `MappingRule`'s `fieldMapping` to a raw message → `ParsedShipmentEvent`. No agent involved |
| `MappingRuleService` | Orchestration: find an existing rule for this fingerprint, or ask the agent and persist a `PROPOSED` rule; also exposes `approve()`/`reject()` |
| `EventTypeMapper` | Extracted out of `JsonProtocolAdapter` in this phase; shared status-string normalization used by both the deterministic adapter and `MappingRuleApplier` |
| `MappingRuleController` | `GET /api/mapping-rules?status=`, `POST /{id}/approve`, `POST /{id}/reject` |
| `MappingPendingApprovalException`, `MappingRejectedException`, `MappingProposalInvalidException`, `MappingRuleNotFoundException` | Domain exceptions mapped to 202, 422, 422, and 404 respectively |

`IngestionService` changes: it now tries the deterministic adapter first (Phase 1, unchanged), and only falls back to `MappingRuleService` when no adapter matches — replacing what used to be a hard 422 (`NoAdapterFoundException`, removed in this phase).

## Flow: ingesting an unknown message shape

```mermaid
sequenceDiagram
    actor Client
    participant Controller as MessageIngestController
    participant Service as IngestionService
    participant Registry as AdapterRegistry
    participant Mapping as MappingRuleService
    participant Fingerprint as MessageFingerprintService
    participant Repo as MappingRuleRepository
    participant Agent as MappingProposalAgent
    participant LLM as ChatClient / Ollama
    participant Applier as MappingRuleApplier
    participant DB as PostgreSQL

    Client->>Controller: POST /api/messages/ingest<br/>{partnerCode, rawMessage}
    Controller->>Service: ingest(partnerCode, rawMessage)
    Service->>Registry: findAdapterFor(rawMessage)
    Registry-->>Service: empty (unknown shape)

    Service->>Mapping: getOrProposeMapping(partner, rawMessage)<br/>[own REQUIRES_NEW transaction]
    Mapping->>Fingerprint: fingerprint(rawMessage)
    Fingerprint-->>Mapping: sha256(sorted top-level keys)
    Mapping->>Repo: findByPartnerAndMessageFingerprint(partner, fingerprint)

    alt a rule already exists for this shape
        Repo-->>Mapping: existing MappingRule (any status)
    else first time seeing this shape - ask the agent
        Repo-->>Mapping: empty
        Mapping->>Agent: propose(rawMessage)
        Agent->>LLM: system + user prompt, structured output
        LLM-->>Agent: FieldMappingProposal {fieldMapping, reasoning}
        Agent-->>Mapping: FieldMappingProposal
        Mapping->>Mapping: validate required canonical fields present
        Mapping->>Repo: save(new MappingRule, status=PROPOSED)
        Repo-->>Mapping: saved and committed
    end
    Mapping-->>Service: MappingRule

    alt status == PROPOSED
        Service-->>Controller: MappingPendingApprovalException
        Controller-->>Client: 202 Accepted {mappingRuleId}
    else status == REJECTED
        Service-->>Controller: MappingRejectedException
        Controller-->>Client: 422 Unprocessable Entity
    else status == APPROVED
        Service->>Applier: apply(rule, rawMessage)
        Applier-->>Service: ParsedShipmentEvent
        Service->>DB: save(ShipmentEvent, mappingRule=rule)
        DB-->>Service: saved
        Service-->>Controller: ShipmentEvent
        Controller-->>Client: 201 Created
    end
```

## Flow: human review

```mermaid
sequenceDiagram
    actor Human
    participant Controller as MappingRuleController
    participant Mapping as MappingRuleService
    participant DB as PostgreSQL

    Human->>Controller: GET /api/mapping-rules?status=PROPOSED
    Controller-->>Human: list of pending MappingRuleResponse

    Human->>Controller: POST /api/mapping-rules/{id}/approve
    Controller->>Mapping: approve(id)
    Mapping->>DB: status=APPROVED, approvedAt=now
    DB-->>Mapping: saved
    Mapping-->>Controller: MappingRule
    Controller-->>Human: 200 OK

    Note over Human,DB: The next message with the same fingerprint<br/>hits the APPROVED branch above - no agent call.
```

## Limitations

- **JSON only:** the agent-assisted path hardcodes `SourceFormat.JSON`. CSV/EDIFACT/X12 support is out of scope for this phase.
- **Structured output isn't 100% reliable:** the model can return an incomplete or malformed mapping. Today's validation only checks that the three required canonical fields (`eventType`, `referenceNumber`, `occurredAt`) are present — real tool-calling and stronger guardrails are deferred to Phase 5.
- **The agent call is a blocking, in-transaction step:** `MappingProposalAgent.propose()` runs synchronously inside the request. Acceptable for a V1 flow, but a real bottleneck if agent proposals become frequent or the model is slow.
- **Local CPU inference is slow:** the first call to a cold Ollama model can take 30–45 seconds (model load + inference); subsequent calls are faster once the model is warm.

## Why this design?

**The fingerprint is the whole guardrail.** `MessageFingerprintService` reduces a message to the SHA-256 of its sorted top-level keys, so "have we seen this shape before" is a single indexed lookup. That's what makes "the agent runs at most once per (partner, shape)" true: once *any* `MappingRule` row exists — `PROPOSED`, `APPROVED`, or `REJECTED` — it's reused as-is, forever.

**`getOrProposeMapping` runs in its own transaction on purpose.** Early on, this method ran inside `IngestionService.ingest()`'s transaction. Since the ingest flow throws `MappingPendingApprovalException` right after proposing a mapping (to return 202), Spring's default rollback-on-`RuntimeException` policy was silently undoing the `MappingRule` insert we'd just made — the 202 response carried a `mappingRuleId` that didn't actually exist in the database. Marking `getOrProposeMapping` as `REQUIRES_NEW` fixed it: the proposal is committed independently of whatever the caller does afterward.

**Approved rules bypass the agent entirely.** `MappingRuleApplier` is a plain, deterministic field-copy — same cost profile as a Phase 1 adapter. The expensive part (the agent call) only ever happens once per shape; every message after that, for that shape, is as fast as the deterministic path.
