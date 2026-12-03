# Roadmap

Single source of truth for where `portrivet` is and what's next. Each shipped phase has its own doc in this folder with components, flow diagrams, and "why this design" rationale; this file just tracks status and the backlog that isn't written up yet.

## Shipped

| Phase | What | Doc |
|---|---|---|
| 1 | Deterministic adapter for one known JSON shape. No agent involved. | [phase-1-deterministic-adapter.md](./phase-1-deterministic-adapter.md) |
| 2 | Agent-assisted mapping for unknown JSON shapes, with human approve/reject, fingerprint-based reuse so the agent never runs twice for the same (partner, shape). | [phase-2-agent-assisted-mapping.md](./phase-2-agent-assisted-mapping.md) |
| 3 | Second deterministic adapter: one known CSV shape. Proves `AdapterRegistry` generalizes across formats with no changes to the registry, service, or controller layer. | [phase-3-csv-protocol-adapter.md](./phase-3-csv-protocol-adapter.md) |

Also done, not phase-numbered: a unit test suite (Mockito-based, no Docker/Ollama needed) covering `EventTypeMapper`, `AdapterRegistry`, `JsonProtocolAdapter`, `CsvProtocolAdapter`, `MessageFingerprintService`, `MappingRuleApplier`, `MappingRuleService`, `IngestionService`.

## Planned

| Phase | What | Why it's next |
|---|---|---|
| 4 | Extend the agent-assisted mapping flow beyond JSON: `MessageFingerprintService` and `MappingRuleApplier` currently assume the raw message is a JSON object; `MappingRuleService` hardcodes `SourceFormat.JSON` when creating a rule. Today an unrecognized CSV shape fails loudly instead of reaching the agent (see Phase 3's Limitations). This phase generalizes fingerprinting/mapping to at least CSV, ideally in a format-agnostic way (e.g. fingerprint on format + structural shape, not "assume JSON"). | Direct, known gap left open by Phase 3. |
| 5 | Stronger agent guardrails: real tool-calling instead of best-effort structured output, and validation beyond "are the 3 required fields present" (e.g. do the referenced keys actually exist in the message, confidence scoring). | Already flagged as a known weak point in Phase 2's Limitations. |
| 6 | Make the agent call in `MappingRuleService.proposeNewMapping()` non-blocking. It runs synchronously inside the request today; acceptable at current volume, a real bottleneck once agent proposals become frequent or the model is under load. | Flagged in Phase 2's Limitations; matters once this moves past demo scale. |
| — | Controller/integration test coverage: `MessageIngestController`, `MappingRuleController`, `GlobalExceptionHandler`, and a real end-to-end flow against Testcontainers Postgres. Current tests are unit-level only (mocked collaborators). | Not phase-numbered — it's cross-cutting test debt, not a feature. |
| — | EDIFACT / X12 support. `SourceFormat` already has enum values for both; no adapter exists for either. | Lower priority than Phase 4/5 — no concrete partner need yet, and these formats are significantly heavier to parse correctly than JSON/CSV. |

## Update this file when

- A phase ships: move its row from Planned to Shipped, link its doc.
- Scope changes mid-flight: edit the Planned row rather than letting the phase doc and this file disagree.
- A new gap is discovered that's worth tracking but not yet scheduled: add it to Planned with a real "why" — this file is only useful if the reasoning stays attached to the item.
