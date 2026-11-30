
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.ProfileResDto;
import com.Lucifer.SocialMediaApp.dto.UserReq;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // only can all other all users
    @GetMapping("/all")
    public ResponseEntity<List<UserRes>> findAll() {
        return new ResponseEntity<>(
                userService.findAll(),
                HttpStatus.OK
        );
    }

    // see other user profile by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProfileResDto> getById(@PathVariable Integer id) {
        return new ResponseEntity<>(
                userService.getById(id),
                HttpStatus.OK
        );
    }

    // Get my profile
    @GetMapping("/me")
    public ResponseEntity<ProfileResDto> getProfile(Authentication auth) {
        return new ResponseEntity<>(
                userService.getProfile(auth),
                HttpStatus.OK
        );
    }

    // Update my profile
    @PutMapping("/me")
    public ResponseEntity<ProfileResDto> updateUser(
            @ModelAttribute UserReq userReq,
            Authentication auth) {
        return new ResponseEntity<>(
                userService.updateUser(userReq, auth),
                HttpStatus.OK
        );
    }

    // Delete my account
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount(Authentication auth) {
        userService.deleteUserAccount(auth);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Follow / Unfollow other user
    @PostMapping("/{userId}/follow")
    public ResponseEntity<ProfileResDto> followUser(
            @PathVariable Integer userId,
            Authentication auth) {
        return new ResponseEntity<>(
                userService.followUser(auth, userId),
                HttpStatus.OK
        );
    }
}
