package com.traverse.protocoladapter.adapter;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Tries each registered {@link ProtocolAdapter} in order and returns the
 * first one whose {@link ProtocolAdapter#supports} check passes.
 *
 * Spring collects all ProtocolAdapter beans into this List automatically.
 */
@Component
public class AdapterRegistry {

    private final List<ProtocolAdapter> adapters;

    public AdapterRegistry(List<ProtocolAdapter> adapters) {
        this.adapters = adapters;
    }

    public Optional<ProtocolAdapter> findAdapterFor(String rawMessage) {
        return adapters.stream()
                .filter(adapter -> adapter.supports(rawMessage))
                .findFirst();
    }
}
