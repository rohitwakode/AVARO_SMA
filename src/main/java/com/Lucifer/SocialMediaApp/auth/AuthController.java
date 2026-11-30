package com.Lucifer.SocialMediaApp.auth;

import com.Lucifer.SocialMediaApp.dto.ProfileResDto;
import com.Lucifer.SocialMediaApp.dto.UserReq;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.security.LoginReq;
import com.Lucifer.SocialMediaApp.security.LoginRes;
import com.Lucifer.SocialMediaApp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/login")
    public LoginRes login(@RequestBody LoginReq loginReq) {
        return authService.login(loginReq);
    }


    // Create user
    @PostMapping("create")
    public ResponseEntity<ProfileResDto> createUser(@ModelAttribute UserReq userReq) {
        return new ResponseEntity<>(
                userService.createUser(userReq),
                HttpStatus.CREATED
        );
    }


    // Send OTP
    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestParam String email) {

        String response = authService.sendOtp(email);

        return ResponseEntity.ok(response);
    }

    // Verify OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody OtpReq otpReq) {

        String token = authService.verifyOtp(otpReq);

        return ResponseEntity.ok(token);
    }

    // Reset Password
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @RequestBody RestTokenReq request) {

        String response = authService.resetPassword(request);

        return ResponseEntity.ok(response);
    }



}
