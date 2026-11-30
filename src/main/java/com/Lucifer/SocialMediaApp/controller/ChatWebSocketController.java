package com.Lucifer.SocialMediaApp.controller;


import com.Lucifer.SocialMediaApp.dto.ChatWsRequest;
import com.Lucifer.SocialMediaApp.dto.MessRes;
import com.Lucifer.SocialMediaApp.service.MessageService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;

import org.springframework.stereotype.Controller;


import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload ChatWsRequest request,
            Principal principal
    ) {

        if (!(principal instanceof Authentication auth)
                || !auth.isAuthenticated()) {
            throw new IllegalStateException("Unauthorized");
        }

        MessRes savedMessage =
                messageService.createTextMessage(
                        auth,
                        request
                );

        messagingTemplate.convertAndSend(
                "/topic/chat/" + request.chat_id(),
                savedMessage
        );
    }
}