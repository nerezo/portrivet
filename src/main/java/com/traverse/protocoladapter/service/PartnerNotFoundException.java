package com.traverse.protocoladapter.service;

public class PartnerNotFoundException extends RuntimeException {

    public PartnerNotFoundException(String partnerCode) {
        super("Unknown partner code: " + partnerCode);
    }
}
