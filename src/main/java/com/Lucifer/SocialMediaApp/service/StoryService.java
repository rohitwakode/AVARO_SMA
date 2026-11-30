package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.StoryReq;
import com.Lucifer.SocialMediaApp.dto.StoryRes;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Story;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.StoryRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final StoryRepo storyRepo;
    private final UserRepo userRepo;
    private final CloudinaryService cloudinaryService;

    //create Story
    @Transactional
    public StoryRes createStory(Authentication auth, StoryReq storyReq) {

        User user = userRepo.findByEmail(auth.getName());
        if (user == null) {
            throw new UserNotFound("User not found");
        }

        String content=cloudinaryService.uploadFile(storyReq.image(), "upload_story");

        Story story = new Story();
        story.setImage(content);
        story.setCaption(storyReq.caption());
        story.setTitle(storyReq.title());
        story.setTimeStamp(LocalDateTime.now());
        story.setUser(user);
        Story savedStory=  storyRepo.save(story);
        return mapToResponse(savedStory);
    }

    //get user story
    public List<StoryRes> getStoryByUSerId(Integer userId) {
        return storyRepo.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    StoryRes mapToResponse(Story story) {
        return new StoryRes(
                story.getId(),
                new UserRes(
                        story.getUser().getId(),
                        story.getUser().getName(),
                        story.getUser().getProfile_image()
                ),
                story.getTitle(),
                story.getImage(),
                story.getCaption()
        );
    }


}
