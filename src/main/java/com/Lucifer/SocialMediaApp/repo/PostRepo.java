package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Post;
import com.Lucifer.SocialMediaApp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepo extends JpaRepository<Post, Integer> {


    List<Post> findDistinctBySaves_Id(Integer userId);

    List<Post> findDistinctByLikes_Id(Integer userId);

    List<Post> findPostByUserId(Integer userId);
}