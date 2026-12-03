package com.traverse.protocoladapter.mapping;

/**
 * Thrown when the agent's {@link FieldMappingProposal} fails basic
 * validation (e.g. missing a source key for a required canonical field).
 */
public class MappingProposalInvalidException extends RuntimeException {

    public MappingProposalInvalidException(String message) {
        super(message);
    }
}
