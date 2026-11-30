package com.Lucifer.SocialMediaApp.dto;


public record ChatWsRequest(
        Integer chat_id,
        String message
) {}