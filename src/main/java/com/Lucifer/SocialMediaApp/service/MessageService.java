package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.ChatWsRequest;
import com.Lucifer.SocialMediaApp.dto.MessReq;
import com.Lucifer.SocialMediaApp.dto.MessRes;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.AccessDenied;
import com.Lucifer.SocialMediaApp.exception.ContentNotFound;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Chat;
import com.Lucifer.SocialMediaApp.model.Message;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.ChatRepo;
import com.Lucifer.SocialMediaApp.repo.MessageRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepo messageRepo;
    private final UserRepo userRepo;
    private final ChatRepo chatRepo;
    private final CloudinaryService cloudinaryService;

    //create message
    @Transactional
    public MessRes createMessage(Authentication auth, MessReq messReq) {
        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("User not found");
        }

        Chat chat = chatRepo.findById(messReq.chat_id())
                .orElseThrow(() ->
                        new ContentNotFound("Chat not found"));
        // SECURITY CHECK
        boolean isMember = chat.getUsers()
                .stream()
                .anyMatch(u -> u.getId().equals(user.getId()));

        if (!isMember) {
            throw new AccessDenied(
                    "You are not a member of this chat"
            );
        }

        Message newMessage = new Message();
        newMessage.setMessage(messReq.message());
        if(messReq.image()!=null && !messReq.image().isEmpty()){
            String image= cloudinaryService.uploadFile(messReq.image(),"message_image");
            newMessage.setImage(image);
        }
        newMessage.setUser(user);
        newMessage.setChat(chat);

        Message savedMessage = messageRepo.save(newMessage);

        return mapToRes(savedMessage);
    }

    @Transactional
    public List<MessRes> getMessages(Authentication auth, Integer chatId) {

        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("User not found");
        }

        Chat chat = chatRepo.findById(chatId)
                .orElseThrow(() ->
                        new ContentNotFound("Chat not found"));

        // SECURITY CHECK
        boolean isMember = chat.getUsers()
                .stream()
                .anyMatch(u -> u.getId().equals(user.getId()));

        if (!isMember) {
            throw new AccessDenied(
                    "You are not allowed to view these messages"
            );
        }

        return messageRepo.findAllByChat_Id(chatId)
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    @Transactional
    public MessRes createTextMessage(
            Authentication auth,
            ChatWsRequest request
    ) {
        if (request.message() == null ||
                request.message().isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty"
            );
        }

        return createMessage(
                auth,
                new MessReq(
                        request.chat_id(),
                        request.message(),
                        null
                )
        );
    }
    @Transactional
    public boolean isChatMember(String email, Integer chatId) {

        User user = userRepo.findByEmail(email);

        if (user == null) {
            return false;
        }

        Chat chat = chatRepo.findById(chatId).orElse(null);

        if (chat == null) {
            return false;
        }

        return chat.getUsers()
                .stream()
                .anyMatch(u -> u.getId().equals(user.getId()));
    }

    private MessRes mapToRes(Message message) {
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
