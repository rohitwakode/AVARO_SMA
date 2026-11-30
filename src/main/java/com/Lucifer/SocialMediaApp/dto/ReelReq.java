package com.Lucifer.SocialMediaApp.dto;

import org.springframework.web.multipart.MultipartFile;

public record ReelReq(
        MultipartFile video,
        String caption
) {
}
