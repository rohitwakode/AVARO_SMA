package com.Lucifer.SocialMediaApp.exception;

import java.time.LocalDateTime;

public record ErrorResponseDto(
        LocalDateTime timeStamp,
        int Status,
        String error,
        Object message,
        String path
) {
}
