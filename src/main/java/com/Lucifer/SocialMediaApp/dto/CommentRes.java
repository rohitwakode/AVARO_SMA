package com.Lucifer.SocialMediaApp.dto;

import com.Lucifer.SocialMediaApp.model.User;

import java.time.LocalDateTime;
import java.util.List;

public record CommentRes(
        Integer Id,
        String comment,
        UserRes userRes,
        List<UserRes> commentLikes,
        LocalDateTime created_at
) {
}
