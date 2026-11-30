package com.Lucifer.SocialMediaApp.dto;

import java.time.LocalDateTime;

public record MessRes(
        Integer id,
        String content,
        String images,
        LocalDateTime createdAt,
        UserRes user
) {
}
