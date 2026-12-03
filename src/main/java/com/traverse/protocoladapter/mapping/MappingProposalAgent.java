package com.traverse.protocoladapter.mapping;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/**
 * Asks the LLM to propose a {@link FieldMappingProposal} for a raw message
 * that no deterministic {@code ProtocolAdapter} recognized. Uses structured
 * output (not free text) so the result is a directly parseable
 * FieldMappingProposal rather than something we'd need to further extract.
 */
@Component
public class MappingProposalAgent {

    private static final String SYSTEM_PROMPT = """
            You are a mapping assistant for a logistics protocol adapter. You will be given a raw \
            JSON message sent by a shipping partner. Propose how the message's top-level fields map \
            onto our canonical shipment-event schema.

            Canonical fields:
            - eventType (REQUIRED): the top-level key holding the shipment status/event value.
            - referenceNumber (REQUIRED): the top-level key holding the shipment/reference identifier.
            - occurredAt (REQUIRED): the top-level key holding an ISO-8601 timestamp of when the event occurred.
            - location (OPTIONAL): the top-level key holding a location/place, if the message has one.

            Rules:
            - fieldMapping must map canonical field name -> the raw message's top-level key name.
            - Only reference top-level keys that literally exist in the given message.
            - Never invent a key that is not present in the message.
            - If the message has no field matching "location", omit it from fieldMapping entirely.
            - Briefly explain your reasoning.
            """;

    private final ChatClient chatClient;

    public MappingProposalAgent(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public FieldMappingProposal propose(String rawMessage) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(rawMessage)
                .call()
                .entity(FieldMappingProposal.class);
    }
}
