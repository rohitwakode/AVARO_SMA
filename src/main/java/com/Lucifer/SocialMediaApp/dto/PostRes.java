package com.Lucifer.SocialMediaApp.dto;

import org.apache.catalina.User;

import java.time.LocalDateTime;
import java.util.List;

public record PostRes(

        Integer id,
        String caption,
        String image,
        LocalDateTime created_at,
        UserRes user,
        List<UserRes> likes,
        List<CommentRes> comments

) {
}
