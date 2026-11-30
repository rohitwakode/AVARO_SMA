
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.ReelReq;
import com.Lucifer.SocialMediaApp.dto.ReelRes;
import com.Lucifer.SocialMediaApp.service.ReelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reels")
@RequiredArgsConstructor
public class ReelController {

    private final ReelService reelService;

    // Get reel by ID
    @GetMapping("/{id}")
    public ResponseEntity<ReelRes> findById(@PathVariable Integer id) {
        return new ResponseEntity<>(
                reelService.findById(id),
                HttpStatus.OK
        );
    }

    // Get all reels
    @GetMapping
    public ResponseEntity<List<ReelRes>> findAll() {
        return new ResponseEntity<>(
                reelService.findAll(),
                HttpStatus.OK
        );
    }

    // Get my all reels
    @GetMapping("/me")
    public ResponseEntity<List<ReelRes>> getAllOfUser(Authentication auth) {
        return new ResponseEntity<>(
                reelService.getAllOfUser(auth),
                HttpStatus.OK
        );
    }

    // Create reel
    @PostMapping
    public ResponseEntity<ReelRes> createReel(
            @ModelAttribute ReelReq reelReq,
            Authentication auth) {

        return new ResponseEntity<>(
                reelService.createReel(reelReq, auth),
                HttpStatus.CREATED
        );
    }

    // Like / Unlike reel
    @PostMapping("/{reelId}/like")
    public ResponseEntity<ReelRes> likeReel(
            @PathVariable Integer reelId,
            Authentication auth) {

        return new ResponseEntity<>(
                reelService.likeReel(reelId, auth),
                HttpStatus.OK
        );
    }

    // Delete reel
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReel(
            @PathVariable Integer id,
            Authentication auth) {

        reelService.DeleteReel(id, auth);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
