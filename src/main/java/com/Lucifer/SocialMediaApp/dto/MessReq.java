package com.Lucifer.SocialMediaApp.dto;

import org.springframework.web.multipart.MultipartFile;

public record MessReq(
        Integer chat_id,
        String message,
        MultipartFile image

) {
}
