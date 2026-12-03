package com.traverse.protocoladapter.adapter;

import com.traverse.protocoladapter.domain.enums.SourceFormat;

/**
 * A deterministic, format-specific translator from a raw partner message to
 * the canonical {@link ParsedShipmentEvent} shape.
 *
 * Adapters are tried in order (see {@link AdapterRegistry}) before any agent
 * involvement — the agent is only invoked when no adapter's {@link #supports}
 * returns true for a given message.
 */
public interface ProtocolAdapter {

    SourceFormat format();

    /**
     * Cheap, side-effect-free check on whether this adapter can likely parse
     * the given raw message (e.g. valid JSON with expected top-level shape).
     */
    boolean supports(String rawMessage);

    /**
     * Parses the raw message into the canonical shape.
     *
     * @throws AdapterParseException if the message passed {@link #supports}
     *                                but could not actually be parsed.
     */
    ParsedShipmentEvent parse(String rawMessage);
}
