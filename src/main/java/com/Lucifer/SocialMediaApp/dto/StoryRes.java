package com.Lucifer.SocialMediaApp.dto;

public record StoryRes(
        Integer id,
        UserRes user,
        String title,
        String image,
        String caption
) {
}
