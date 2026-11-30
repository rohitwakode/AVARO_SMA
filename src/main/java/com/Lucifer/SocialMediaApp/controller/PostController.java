
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.PostReq;
import com.Lucifer.SocialMediaApp.dto.PostRes;
import com.Lucifer.SocialMediaApp.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // Get all posts
    @GetMapping
    public ResponseEntity<List<PostRes>> getAllPosts() {
        return new ResponseEntity<>(
                postService.getAllPosts(),
                HttpStatus.OK
        );
    }

    //other post that save by user
    @GetMapping("/saved")
    public ResponseEntity<List<PostRes>> getSavedPosts(Authentication auth) {
        return new ResponseEntity<>(postService.getSavedPosts(auth), HttpStatus.OK);
    }

    // other post that are liked by user
    @GetMapping("/liked")
    public ResponseEntity<List<PostRes>> getLikedPosts(Authentication auth) {
        return new ResponseEntity<>(postService.getLikedPosts(auth), HttpStatus.OK);
    }

    // Get all my posts
    @GetMapping("/me")
    public ResponseEntity<List<PostRes>> getAllPostsByUserId(
            Authentication auth) {

        return new ResponseEntity<>(
                postService.getAllPostsByUserId(auth),
                HttpStatus.OK
        );
    }

    // Get post by ID
    @GetMapping("/{id}")
    public ResponseEntity<PostRes> getPostById(
            @PathVariable Integer id) {

        return new ResponseEntity<>(
                postService.getPostById(id),
                HttpStatus.OK
        );
    }

    // Create post
    @PostMapping
    public ResponseEntity<PostRes> createPost(
            @ModelAttribute PostReq postReq,
            Authentication auth) {

        return new ResponseEntity<>(
                postService.createPost(postReq, auth),
                HttpStatus.CREATED
        );
    }

    // Update post
    @PutMapping("/{id}")
    public ResponseEntity<PostRes> updatePost(
            @RequestBody PostReq postReq,
            Authentication auth) {

        return new ResponseEntity<>(
                postService.updatePost(postReq, auth),
                HttpStatus.OK
        );
    }

    // Like / Unlike post
    @PostMapping("/{postId}/like")
    public ResponseEntity<PostRes> likePost(
            @PathVariable Integer postId,
            Authentication auth) {

        return new ResponseEntity<>(
                postService.likePost(postId, auth),
                HttpStatus.OK
        );
    }

    // Save / Unsave post
    @PutMapping("/{id}/save")
    public ResponseEntity<PostRes> savedPost(
            @PathVariable Integer id,
            Authentication auth) {
        return new ResponseEntity<>(postService.savedPost(id, auth), HttpStatus.OK);
    }

    // Delete post
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Integer postId,
            Authentication auth) {

        postService.deletePost(postId, auth);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
