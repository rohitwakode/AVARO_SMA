package com.Lucifer.SocialMediaApp.dto;

import java.util.List;

public record ChatRes(
        int id,
        List<MessRes> messages
) {
}
