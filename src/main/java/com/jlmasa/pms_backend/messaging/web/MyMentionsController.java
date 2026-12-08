package com.jlmasa.pms_backend.messaging.web;

import com.jlmasa.pms_backend.messaging.dto.MessageResponse;
import com.jlmasa.pms_backend.messaging.service.MessageQueryService;
import com.jlmasa.pms_backend.security.PmsPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/me/mentions")
public class MyMentionsController {

    private final MessageQueryService messageQueryService;

    public MyMentionsController(MessageQueryService messageQueryService) {
        this.messageQueryService = messageQueryService;
    }

    @GetMapping
    public List<MessageResponse> myMentions(PmsPrincipal principal) {
        return messageQueryService.myMentions(principal);
    }
}