package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.ChatReq;
import com.Lucifer.SocialMediaApp.dto.ChatRes;
import com.Lucifer.SocialMediaApp.model.Chat;
import com.Lucifer.SocialMediaApp.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatRes createConversation
            (Authentication auth,
             @RequestBody ChatReq chatReq) {
        return chatService.createChat(auth,chatReq);
    }

    @GetMapping("/all")
    public List<ChatRes> getAllUsersChats(Authentication auth ) {
        return chatService.getAllUsersChats(auth);
    }

}
