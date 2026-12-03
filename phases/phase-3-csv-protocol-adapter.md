# Phase 3: CSV Protocol Adapter

## Goal

Prove that the Phase 1 architecture actually generalizes beyond a single format: add a second deterministic `ProtocolAdapter` for a known, fixed-shape CSV message, with zero changes to `AdapterRegistry`, `IngestionService`, or the agent-assisted mapping flow.

This is a narrow, low-risk extension of Phase 1 — not a new architectural layer. The agent-assisted path (Phase 2) remains JSON-only; a CSV message with an unrecognized header set now falls through to it and will be rejected or mis-fingerprinted today (see Limitations).

## Components

| Class | Responsibility |
|---|---|
| `CsvProtocolAdapter` | The CSV counterpart to `JsonProtocolAdapter`: a header line followed by exactly one data line, with `status`/`reference`/`timestamp` required columns and an optional `location` column |

No other class changed. `AdapterRegistry` already iterates every `ProtocolAdapter` bean Spring collects — adding a second bean was sufficient for it to be tried automatically.

## Supported shape

```
status,reference,location,timestamp
DELIVERED,SHP-123,Lelystad,2026-08-12T10:00:00Z
```

- Header matching is case-insensitive (`Status`, `STATUS`, `status` all work); `JsonProtocolAdapter`'s JSON key matching is not, which is an intentional, pre-existing asymmetry between the two adapters.
- No quoted-field/escaping support — matching this adapter's "one fixed shape" scope, same as `JsonProtocolAdapter` only recognizing one fixed JSON shape.
- Exactly one header line + one data line is required; zero or multiple data lines are rejected by `supports()`, so a multi-row CSV batch is out of scope (see Limitations).

## Why this design?

**No registry/service changes needed.** This is the whole point of the Phase 1 architecture: `AdapterRegistry.findAdapterFor()` tries every registered `ProtocolAdapter` and picks the first match. Adding `CsvProtocolAdapter` as a second `@Component` was enough — nothing about `IngestionService`, the controller, or the exception mapping needed to know a new format exists.

**Deterministic-first still applies.** Same rationale as Phase 1: a known, fixed CSV shape should never cost an LLM call. The agent is reserved for shapes nothing deterministic recognizes.

## Limitations

- **One CSV shape only**, same restriction `JsonProtocolAdapter` has for JSON. A partner using different CSV column names needs either a new adapter or (once Phase 4 lands) an agent-proposed mapping.
- **Single-record only.** Each `POST /api/messages/ingest` call still produces exactly one `ShipmentEvent`, consistent with the JSON adapter. A CSV file with many data rows is not supported — that would require a batch-ingest endpoint, which doesn't exist yet.
- **The agent-assisted path is still JSON-only.** If a CSV message doesn't match `CsvProtocolAdapter.supports()`, it falls through to `MappingRuleService.getOrProposeMapping()`, which calls `MessageFingerprintService.fingerprint()` — that method does `objectMapper.readTree(rawMessage)` and throws `AdapterParseException` for anything that isn't a JSON object. So today, an unrecognized CSV shape fails loudly instead of reaching the agent. Extending the agent-assisted flow to CSV (and other formats) is Phase 4.
