# Phase 1: Deterministic Protocol Adapter

## Goal

Turn shipment-event messages from partners into a canonical `ShipmentEvent` record, fully deterministically and fast, with **no LLM/agent call**, as long as the message has a known and fixed shape.

This phase is the project's foundation: the agent never gets involved. The goal is to build the first (agent-free) half of the "the agent shouldn't run on every message, only when a genuinely unknown format shows up" architecture.

## Components

| Class | Responsibility |
|---|---|
| `Partner` | The business partner sending the message (`code`, `name`) |
| `ShipmentEvent` | The canonical, persisted event record (`eventType`, `referenceNumber`, `location`, `occurredAt`, `sourceFormat`, raw message) |
| `ProtocolAdapter` (interface) | `format()`, `supports(rawMessage)`, `parse(rawMessage)` — the deterministic-translator contract each format implements |
| `JsonProtocolAdapter` | The **only** format supported in V1: plain JSON with `status`/`reference`/`location`/`timestamp` fields |
| `EventTypeMapper` | Normalizes the raw `status` string (`"DELIVERED"`, `"picked-up"`, etc.) into the canonical `EventType` enum |
| `AdapterRegistry` | Tries every `ProtocolAdapter` bean Spring collects, in order, and uses the first one whose `supports()` returns true |
| `IngestionService` | Orchestration: find the partner, find an adapter, parse, save as `ShipmentEvent` |
| `MessageIngestController` | `POST /api/messages/ingest` — the single entry point exposed to the outside world |
| `GlobalExceptionHandler` | Translates domain exceptions into HTTP status codes |

The `MappingRule` entity and table already exist in the schema from this phase onward (designed up front to make Phase 2 possible), but the V1 flow **never uses it** — every `ShipmentEvent.mappingRule` is `null`.

## Flow

```mermaid
sequenceDiagram
    actor Client
    participant Controller as MessageIngestController
    participant Service as IngestionService
    participant Registry as AdapterRegistry
    participant Adapter as JsonProtocolAdapter
    participant DB as PostgreSQL

    Client->>Controller: POST /api/messages/ingest<br/>{partnerCode, rawMessage}
    Controller->>Service: ingest(partnerCode, rawMessage)

    Service->>DB: findByCode(partnerCode)
    alt partner not found
        DB-->>Service: empty
        Service-->>Controller: PartnerNotFoundException
        Controller-->>Client: 404 Not Found
    else partner found
        Service->>Registry: findAdapterFor(rawMessage)
        Registry->>Adapter: supports(rawMessage)?

        alt known JSON shape (adapter matched)
            Adapter-->>Registry: true
            Service->>Adapter: parse(rawMessage)
            Adapter-->>Service: ParsedShipmentEvent
            Service->>DB: save(ShipmentEvent)
            DB-->>Service: saved
            Service-->>Controller: ShipmentEvent
            Controller-->>Client: 201 Created
        else unknown format (no adapter matched)
            Adapter-->>Registry: false
            Service-->>Controller: NoAdapterFoundException
            Controller-->>Client: 422 Unprocessable Entity
        end
    end
```

## Limitations

- **Single format:** V1 only recognizes one fixed JSON shape (`status`, `reference`, `location`, `timestamp`). No separate adapters exist yet for CSV, EDIFACT, or X12.
- **New format = code change:** if a partner uses a different field name/shape, the only fix is writing and deploying a new `ProtocolAdapter` implementation.
- **No agent, no learning:** when `AdapterRegistry` can't find any adapter, the flow simply stops there (422 in V1). This is exactly where **Phase 2** picks up: the branch that throws `NoAdapterFoundException` was removed in Phase 2 and replaced with the agent-assisted mapping flow (see `phases/phase-2-agent-assisted-mapping.md`).

## Why this design?

Putting deterministic adapters ahead of the agent is a deliberate architectural choice: for known, high-volume formats, an LLM call is both unnecessary cost and unnecessary latency. The agent should only get involved when a message shape genuinely hasn't been seen before — and that distinction is exactly the moment `AdapterRegistry.findAdapterFor()` comes back empty.
