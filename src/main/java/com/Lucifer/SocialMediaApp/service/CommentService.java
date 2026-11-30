package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.CommentReq;
import com.Lucifer.SocialMediaApp.dto.CommentRes;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.ResourceNotFound;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Comment;
import com.Lucifer.SocialMediaApp.model.Post;
import com.Lucifer.SocialMediaApp.model.Reel;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.CommentRepo;
import com.Lucifer.SocialMediaApp.repo.PostRepo;
import com.Lucifer.SocialMediaApp.repo.ReelRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepo commentRepo;
    private final UserRepo userRepo;
    private final PostRepo postRepo;
    private final ReelRepo reelRepo;

    //comment on post
    @Transactional
    public CommentRes commentOnPost(
            Integer postId,
            CommentReq commentReq ,
            Authentication authentication) {

        User user= userRepo.findByEmail(authentication.getName());
        if(user==null){
            throw new UserNotFound("user not found");
        }
        Post post=postRepo.findById(postId)
                .orElseThrow(()-> new ResourceNotFound("post not found"));
        Comment comment= new Comment();
        comment.setComment(commentReq.comment());
        comment.setPost(post);
        comment.setUser(user);
        comment.setCreatedAt(LocalDateTime.now());
        Comment savedComment= commentRepo.save(comment);
        post.getComments().add(savedComment);
        postRepo.save(post);
        return mapToComment(savedComment);
    }

    //comment on a reel
    @Transactional
    public CommentRes commentOnReel(
            Integer reelId,
            CommentReq commentReq ,
            Authentication authentication) {

        User user= userRepo.findByEmail(authentication.getName());
        if(user==null){
            throw new UserNotFound("user not found");
        }

        Reel reel=reelRepo.findById(reelId)
                .orElseThrow(()-> new ResourceNotFound("reel not found"));

        Comment comment= new Comment();
        comment.setComment(commentReq.comment());
        comment.setReel(reel);
        comment.setUser(user);
        comment.setCreatedAt(LocalDateTime.now());
        Comment savedComment= commentRepo.save(comment);
        reel.getComments().add(savedComment);
        reelRepo.save(reel);
        return mapToComment(savedComment);
    }

    //like comment
    public CommentRes likeComment( Integer commentId, Authentication authentication) {

        User user= userRepo.findByEmail(authentication.getName());
        if(user == null){
            throw new UserNotFound("user not found");
        }
        Comment comment = commentRepo.findById(commentId)
                .orElseThrow(()-> new ResourceNotFound("comment not found"));

        if(!comment.getCommentLikes().contains(user)){
            comment.getCommentLikes().add(user);
        }else {
            comment.getCommentLikes().remove(user);
        }
       Comment savedComment= commentRepo.save(comment);
        return mapToComment(savedComment);
    }

    //helper method
    CommentRes mapToComment(Comment comment){
        return new CommentRes(
                comment.getId(),
                comment.getComment(),
                new UserRes(
                        comment.getUser().getId(),
                        comment.getUser().getName(),
                        comment.getUser().getProfile_image()
                ),
                comment.getCommentLikes()
                        .stream()
                        .map(like->new UserRes(
                                like.getId(),
                                like.getName(),
                                like.getProfile_image()
                        ))
                        .toList(),
                comment.getCreatedAt()

        );
    }
}
