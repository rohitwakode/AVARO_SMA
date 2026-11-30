package com.Lucifer.SocialMediaApp.repo;

import com.Lucifer.SocialMediaApp.model.Post;
import com.Lucifer.SocialMediaApp.model.Reel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReelRepo extends JpaRepository<Reel, Integer> {
    List<Reel> findReelByUserId(Integer userId);
}