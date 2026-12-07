package com.jlmasa.pms_backend.integration.service;

import com.jlmasa.pms_backend.integration.domain.Integration;
import com.jlmasa.pms_backend.integration.domain.IntegrationEvent;
import com.jlmasa.pms_backend.integration.repository.IntegrationEventRepository;
import com.jlmasa.pms_backend.integration.repository.IntegrationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.UUID;

@Service
public class IntegrationEventProcessor {

    private final IntegrationRepository integrationRepository;
    private final IntegrationEventRepository integrationEventRepository;
    private final WebhookSignatureVerifier signatureVerifier;
    private final Clock clock;

    public IntegrationEventProcessor(IntegrationRepository integrationRepository,
                                     IntegrationEventRepository integrationEventRepository,
                                     WebhookSignatureVerifier signatureVerifier, Clock clock){
        this.integrationRepository = integrationRepository;
        this.integrationEventRepository = integrationEventRepository;
        this.signatureVerifier = signatureVerifier;
        this.clock = clock;
    }

    public static class InvalidSignature extends RuntimeException{}

    @Transactional
    public IntegrationEvent ingest(UUID integrationId, String rawPayload, String providedSignature,
                                   String externalEventId, String eventType){
        Integration integration = integrationRepository.findById(integrationId).orElseThrow();
        String sharedSecret = resolveSecretFromEnvironment(integration.getSecretReference());
        if (!signatureVerifier.isValid(rawPayload, providedSignature, sharedSecret)){
            throw new InvalidSignature();
        }

        try{
            IntegrationEvent event = integrationEventRepository.save(
                    new IntegrationEvent(integration, eventType, rawPayload, clock.instant()));
            processAsync(event.getId());
            return event;
        }catch (DataIntegrityViolationException alreadyProcessed){
            return integrationEventRepository.findByIntegrationIdAndExternalEventId(integrationId, externalEventId).orElseThrow();
        }
    }
    private void processAsync (UUID integrationEventId){}

    private String resolveSecretFromEnvironment (String secretReference){
        String value = System.getenv(secretReference);
        if(value == null){
        throw new IllegalStateException("No secret found for reference: "+secretReference);
        }
        return value;
    }
}
