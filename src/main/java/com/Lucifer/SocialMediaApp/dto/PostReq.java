package com.Lucifer.SocialMediaApp.dto;

import org.springframework.web.multipart.MultipartFile;

public record PostReq(
        String caption,

        MultipartFile image
        ) {
}
