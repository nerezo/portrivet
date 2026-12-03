package com.traverse.protocoladapter.adapter;

import com.traverse.protocoladapter.domain.enums.SourceFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdapterRegistryTest {

    @Mock
    private ProtocolAdapter first;

    @Mock
    private ProtocolAdapter second;

    @Test
    void returnsFirstAdapterThatSupportsTheMessage() {
        when(first.supports("raw")).thenReturn(false);
        when(second.supports("raw")).thenReturn(true);
        lenient().when(second.format()).thenReturn(SourceFormat.JSON);

        AdapterRegistry registry = new AdapterRegistry(List.of(first, second));

        Optional<ProtocolAdapter> result = registry.findAdapterFor("raw");

        assertThat(result).containsSame(second);
    }

    @Test
    void stopsAtTheFirstMatchAndNeverChecksLaterAdapters() {
        when(first.supports("raw")).thenReturn(true);

        AdapterRegistry registry = new AdapterRegistry(List.of(first, second));

        Optional<ProtocolAdapter> result = registry.findAdapterFor("raw");

        assertThat(result).containsSame(first);
        verifyNoInteractions(second);
    }

    @Test
    void returnsEmptyWhenNoAdapterSupportsTheMessage() {
        when(first.supports("raw")).thenReturn(false);
        when(second.supports("raw")).thenReturn(false);

        AdapterRegistry registry = new AdapterRegistry(List.of(first, second));

        assertThat(registry.findAdapterFor("raw")).isEmpty();
    }
}
