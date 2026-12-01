package com.Lucifer.SocialMediaApp.service;


import com.Lucifer.SocialMediaApp.dto.ChatReq;
import com.Lucifer.SocialMediaApp.dto.ChatRes;
import com.Lucifer.SocialMediaApp.dto.MessRes;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.AccessDenied;
import com.Lucifer.SocialMediaApp.exception.ContentNotFound;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Chat;
import com.Lucifer.SocialMediaApp.model.Message;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.ChatRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRepo chatRepo;
    private final UserRepo userRepo;

    //create chat
    @Transactional
    public ChatRes createChat(Authentication auth,ChatReq chatReq) {

        User user1= userRepo.findByEmail(auth.getName());
        if(user1==null){
            throw new UserNotFound("User not found");
        }
        User user2= userRepo.findById(chatReq.userId())
                .orElseThrow(()-> new UserNotFound("User not found"));

        Chat existingChat = chatRepo.findConversationBetweenUsers(user1.getId(), user2.getId());
        if (existingChat != null) {
            return mapToRes(existingChat);
        }
        Chat chat = new Chat();
        chat.getChatName();
        chat.getChatImage();
        chat.getUsers().add(user1);
        chat.getUsers().add(user2);
        chat.setCreatedAt(LocalDateTime.now());
        Chat savedChat= chatRepo.save(chat);
        return mapToRes(savedChat);
    }

    //getMyAllChats
    public List<ChatRes> getAllUsersChats(Authentication auth) {
        int userId= userRepo.findByEmail(auth.getName()).getId();
        return chatRepo.findByUserId(userId)
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    @Transactional
    public ChatRes getChatById(Authentication auth, int id) {
        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("User not found");
        }
        Chat chat = chatRepo.findById(id)
                .orElseThrow(() -> new ContentNotFound("Chat not found"));

        boolean isMember = chat.getUsers()
                .stream()
                .anyMatch(u -> u.getId().equals(user.getId()));

        if (!isMember) {
            throw new AccessDenied("You cannot access this chat");
        }
        return mapToRes(chat);
    }

    //helper
    ChatRes mapToRes(Chat chat) {
        return new ChatRes(
                chat.getId(),
                chat.getMessages()
                        .stream()
                        .map(this::mapMessageToRes)
                        .toList()
        );
    }
    //helper
    MessRes mapMessageToRes(Message message) {
        return new MessRes(
                message.getId(),
                message.getMessage(),
                message.getImage(),
                message.getCreatedAt(),
                new UserRes(
                        message.getUser().getId(),
                        message.getUser().getName(),
                        message.getUser().getProfile_image()
                )
        );
    }
}
