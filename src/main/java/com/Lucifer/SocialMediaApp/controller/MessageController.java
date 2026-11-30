package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.MessReq;
import com.Lucifer.SocialMediaApp.dto.MessRes;
import com.Lucifer.SocialMediaApp.model.Message;
import com.Lucifer.SocialMediaApp.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mess")
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public MessRes sendMessage(
            Authentication auth,
            @ModelAttribute MessReq messReq){
        return messageService.createMessage(auth,messReq);
    }

    @GetMapping("/{chatId}")
    public List<MessRes> getMessages(
            Authentication auth
            ,@PathVariable int chatId){
        return messageService.getMessages( auth,chatId);
    }

}
