package com.traverse.protocoladapter.web;

import com.traverse.protocoladapter.adapter.AdapterParseException;
import com.traverse.protocoladapter.mapping.MappingPendingApprovalException;
import com.traverse.protocoladapter.mapping.MappingProposalInvalidException;
import com.traverse.protocoladapter.mapping.MappingRejectedException;
import com.traverse.protocoladapter.mapping.MappingRuleNotFoundException;
import com.traverse.protocoladapter.service.PartnerNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PartnerNotFoundException.class)
    public ResponseEntity<Object> handlePartnerNotFound(PartnerNotFoundException e) {
        return errorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AdapterParseException.class)
    public ResponseEntity<Object> handleAdapterParseFailure(AdapterParseException e) {
        return errorResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(MappingPendingApprovalException.class)
    public ResponseEntity<Object> handleMappingPendingApproval(MappingPendingApprovalException e) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.ACCEPTED.value(),
                "message", e.getMessage(),
                "mappingRuleId", e.getMappingRuleId()
        ));
    }

    @ExceptionHandler(MappingRejectedException.class)
    public ResponseEntity<Object> handleMappingRejected(MappingRejectedException e) {
        return errorResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(MappingProposalInvalidException.class)
    public ResponseEntity<Object> handleMappingProposalInvalid(MappingProposalInvalidException e) {
        return errorResponse(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(MappingRuleNotFoundException.class)
    public ResponseEntity<Object> handleMappingRuleNotFound(MappingRuleNotFoundException e) {
        return errorResponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidation(MethodArgumentNotValidException e) {
        return errorResponse(HttpStatus.BAD_REQUEST, "Validation failed: " + e.getMessage());
    }

    private ResponseEntity<Object> errorResponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        ));
    }
}
