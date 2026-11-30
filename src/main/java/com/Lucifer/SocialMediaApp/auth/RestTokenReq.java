package com.Lucifer.SocialMediaApp.auth;

public record RestTokenReq(
        String email,
        String token,
        String password
) {
}
