package com.Lucifer.SocialMediaApp.dto;

import org.springframework.web.multipart.MultipartFile;

public record UserReq(
        String name,
        String email,
        MultipartFile profile_image,
        String password
) {
}
