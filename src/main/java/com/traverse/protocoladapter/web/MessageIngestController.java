package com.traverse.protocoladapter.web;

import com.traverse.protocoladapter.domain.ShipmentEvent;
import com.traverse.protocoladapter.service.IngestionService;
import com.traverse.protocoladapter.web.dto.IngestMessageRequest;
import com.traverse.protocoladapter.web.dto.ShipmentEventResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageIngestController {

    private final IngestionService ingestionService;

    public MessageIngestController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<ShipmentEventResponse> ingest(@Valid @RequestBody IngestMessageRequest request) {
        ShipmentEvent event = ingestionService.ingest(request.partnerCode(), request.rawMessage());
        return ResponseEntity.status(HttpStatus.CREATED).body(ShipmentEventResponse.from(event));
    }
}
