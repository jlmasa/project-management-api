package com.jlmasa.pms_backend.messaging.web;

import com.jlmasa.pms_backend.messaging.service.MessageService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/messages/{messageId}")
public class MessageItemController {

    private final MessageService messageService;

    public MessageItemController(MessageService messageService) {
        this.messageService = messageService;
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(PmsPrincipal principal, @PathVariable UUID messageId) {
        messageService.softDelete(principal, messageId);
    }
}