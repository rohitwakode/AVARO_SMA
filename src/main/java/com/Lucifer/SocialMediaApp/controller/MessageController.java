
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.MessReq;
import com.Lucifer.SocialMediaApp.dto.MessRes;
import com.Lucifer.SocialMediaApp.service.MessageService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mess")
public class MessageController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping
    public MessRes sendMessage(
            Authentication auth,
            @ModelAttribute MessReq messReq
    ) {

        // Save message in database
        MessRes savedMessage =
                messageService.createMessage(auth, messReq);

        // Broadcast to everyone subscribed to this chat
        messagingTemplate.convertAndSend(
                "/topic/chat/" + messReq.chat_id(),
                savedMessage
        );

        return savedMessage;
    }

    @GetMapping("/{chatId}")
    public List<MessRes> getMessages(
            Authentication auth,
            @PathVariable int chatId
    ) {

        return messageService.getMessages(auth, chatId);
    }
}
