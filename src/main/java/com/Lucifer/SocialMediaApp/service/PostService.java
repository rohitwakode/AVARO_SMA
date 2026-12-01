package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.CommentRes;
import com.Lucifer.SocialMediaApp.dto.PostReq;
import com.Lucifer.SocialMediaApp.dto.PostRes;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.AccessDenied;
import com.Lucifer.SocialMediaApp.exception.ResourceNotFound;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Post;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.PostRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final UserRepo userRepo;
    private final PostRepo postRepo;
    private final CloudinaryService cloudinaryService;

    //getAllPosts
    public List<PostRes> getAllPosts() {
        return postRepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    //getAllUSersPost
    public List<PostRes> getAllPostsByUserId(Authentication auth) {
        int userId = userRepo.findByEmail(auth.getName()).getId();
        return postRepo.findPostByUserId(userId)
               .stream()
               .map(this::mapToRes)
               .toList();
    }

    //getPostById
    public PostRes getPostById(Integer id) {
        Post post = postRepo.findById(id)
                .orElseThrow(()-> new ResourceNotFound("post not available") );
        return mapToRes(post);
    }

    //getAllPostsSavedByUser
    public List<PostRes> getSavedPosts(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("Username not found");
        }
        return postRepo.findDistinctBySaves_Id(user.getId())
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    //getAllPostLikeByUser
    public List<PostRes> getLikedPosts(Authentication auth) {
        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("Username not found");
        }
        return postRepo.findDistinctByLikes_Id(user.getId())
                .stream()
                .map(this::mapToRes)
                .toList();
    }


    //createPost
    @Transactional
    public PostRes createPost(PostReq postReq, Authentication auth){
        User user= userRepo.findByEmail(auth.getName());
        if (user==null){
            throw new UserNotFound("Username not found");
        }
        String image= cloudinaryService.uploadFile(postReq.image(), "post_image");

        Post post= new Post();
        post.setCaption(postReq.caption());
        post.setImage(image);
        post.setCreatedAt(LocalDateTime.now());
        post.setUser(user);
        Post newpost= postRepo.save(post);
        return mapToRes(newpost);
    }

    //updatePost
    public PostRes updatePost(PostReq postReq, Authentication auth){
        return null;
    }

    //like post
    public PostRes likePost(Integer postId, Authentication auth) {
        User user= userRepo.findByEmail(auth.getName());
        if (user==null){
            throw new UserNotFound("Username not found");
        }
        Post post= postRepo.findById(postId)
                .orElseThrow(()-> new ResourceNotFound("post not available"));

        if (post.getLikes().contains(user)) {
            // Unlike the post
            post.getLikes().remove(user);
        } else {
            // Like the post
            post.getLikes().add(user);
        }
        Post likedPost=postRepo.save(post);
        return mapToRes(likedPost);
    }

    //saved post
    public PostRes savedPost(Integer id, Authentication auth) {

        User user= userRepo.findByEmail(auth.getName());
        if (user==null){
            throw new UserNotFound("Username not found");
        }
        Post post= postRepo.findById(id)
                .orElseThrow(()-> new ResourceNotFound("post not available"));

        if (post.getSaves().contains(user)) {
            post.getSaves().remove(user);
        }
        else  {
            post.getSaves().add(user);
        }
        Post savedPost=postRepo.save(post);
        return mapToRes(savedPost);
    }

    //delete Post
    @Transactional
    public void deletePost (Integer postId,Authentication auth)  {
        Post post= postRepo.findById(postId)
                .orElseThrow(()->new ResourceNotFound("Post not found"));
        User user = userRepo.findByEmail(auth.getName());

        if (post.getUser().getId()!= user.getId()) {
            throw new AccessDenied("you cant delete someones post");
        }
        postRepo.delete(post);
    }

    //helper
    PostRes mapToRes(Post post){
        return new PostRes(
                post.getId(),
                post.getCaption(),
                post.getImage(),
                post.getCreatedAt(),
                new UserRes(
                        post.getUser().getId(),
                        post.getUser().getName(),
                        post.getUser().getProfile_image()
                ),
                //likes
                post.getLikes()
                        .stream()
                        .map(user -> new UserRes(
                                user.getId(),
                                user.getName(),
                                user.getProfile_image()))
                        .toList()
                //comment
                ,post.getComments()
                .stream()
                .map(comment -> new CommentRes(
                        comment.getId(),
                        comment.getComment(),
                        new UserRes(
                                comment.getUser().getId(),
                                comment.getUser().getName(),
                                comment.getUser().getProfile_image()
                        ),
                        //commentLikes
                        comment.getCommentLikes()
                                .stream()
                                .map(commentLikes ->
                                        new UserRes(
                                        commentLikes.getId(),
                                        commentLikes.getName(),
                                        commentLikes.getProfile_image()))
                                .toList(),
                        comment.getCreatedAt()
                ))
                .toList()
        );
    }
}
