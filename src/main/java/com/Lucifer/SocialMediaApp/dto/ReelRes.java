package com.Lucifer.SocialMediaApp.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReelRes(
        Integer id,
        String video,
        String caption,
        UserRes user,
        LocalDateTime created_at,
        List<UserRes> likes,
        List<CommentRes>comments

) {
}
