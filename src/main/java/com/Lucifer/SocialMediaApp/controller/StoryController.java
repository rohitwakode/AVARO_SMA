
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.StoryReq;
import com.Lucifer.SocialMediaApp.dto.StoryRes;
import com.Lucifer.SocialMediaApp.service.StoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;

    // Create story
    @PostMapping
    public ResponseEntity<StoryRes> createStory(
            Authentication auth,
            @ModelAttribute StoryReq storyReq) {

        return new ResponseEntity<>(
                storyService.createStory(auth, storyReq),
                HttpStatus.CREATED
        );
    }

    // Get stories by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<StoryRes>> getStoryByUserId(
            @PathVariable Integer userId) {

        return new ResponseEntity<>(
                storyService.getStoryByUSerId(userId),
                HttpStatus.OK
        );
    }
}
