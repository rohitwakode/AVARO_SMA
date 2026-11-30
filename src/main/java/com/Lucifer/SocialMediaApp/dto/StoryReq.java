package com.Lucifer.SocialMediaApp.dto;

import org.springframework.web.multipart.MultipartFile;

public record StoryReq(
        String title,
        String caption,
        MultipartFile image
) {
}
