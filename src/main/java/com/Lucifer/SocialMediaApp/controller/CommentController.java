
package com.Lucifer.SocialMediaApp.controller;

import com.Lucifer.SocialMediaApp.dto.CommentReq;
import com.Lucifer.SocialMediaApp.dto.CommentRes;
import com.Lucifer.SocialMediaApp.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // Comment on post
    @PostMapping("/post/{postId}")
    public ResponseEntity<CommentRes> commentOnPost(
            @PathVariable Integer postId,
            @RequestBody CommentReq commentReq,
            Authentication auth) {

        return new ResponseEntity<>(
                commentService.commentOnPost(postId, commentReq, auth),
                HttpStatus.CREATED
        );
    }

    // Comment on reel
    @PostMapping("/reel/{reelId}")
    public ResponseEntity<CommentRes> commentOnReel(
            @PathVariable Integer reelId,
            @RequestBody CommentReq commentReq,
            Authentication auth) {

        return new ResponseEntity<>(
                commentService.commentOnReel(reelId, commentReq, auth),
                HttpStatus.CREATED
        );
    }

    // Like / Unlike comment
    @PostMapping("/{commentId}/like")
    public ResponseEntity<CommentRes> likeComment(
            @PathVariable Integer commentId,
            Authentication auth) {

        return new ResponseEntity<>(
                commentService.likeComment(commentId, auth),
                HttpStatus.OK
        );
    }
}
