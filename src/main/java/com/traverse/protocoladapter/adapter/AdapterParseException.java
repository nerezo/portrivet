package com.traverse.protocoladapter.adapter;

public class AdapterParseException extends RuntimeException {

    public AdapterParseException(String message, Throwable cause) {
        super(message, cause);
    }

    public AdapterParseException(String message) {
        super(message);
    }
}
