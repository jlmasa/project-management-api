package com.jlmasa.pms_backend.integration.web;

import com.jlmasa.pms_backend.integration.service.IntegrationEventProcessor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/webhooks/{integrationId}")
public class WebhookController {

    private final IntegrationEventProcessor integrationEventProcessor;

    public WebhookController(IntegrationEventProcessor integrationEventProcessor){
        this.integrationEventProcessor = integrationEventProcessor;
    }

    @PostMapping
    public ResponseEntity<Void> receive(@PathVariable UUID integrationId,
                                        @RequestHeader("X-Webhook-Signature") String signature,
                                        @RequestHeader(value = "X-Event-Id", required = false) String externalEventId,
                                        @RequestHeader(value = "X-Event-Type", required = false) String eventType,
                                        @RequestBody String rawPayload){
        try{
            integrationEventProcessor.ingest(integrationId, rawPayload, signature, externalEventId, eventType);
            return ResponseEntity.ok().build();
        }  catch (IntegrationEventProcessor.InvalidSignature ex){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
