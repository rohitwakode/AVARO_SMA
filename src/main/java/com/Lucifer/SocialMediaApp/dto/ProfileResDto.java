package com.Lucifer.SocialMediaApp.dto;

import com.Lucifer.SocialMediaApp.model.User;

import java.util.List;

public record ProfileResDto(

        Integer id,
        String name,
        String profile_Image,
        List<UserRes> followers,
        List<UserRes> followings
) {
}
