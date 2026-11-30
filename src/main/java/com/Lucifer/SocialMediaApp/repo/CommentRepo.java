package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepo extends JpaRepository<Comment, Integer> {
}