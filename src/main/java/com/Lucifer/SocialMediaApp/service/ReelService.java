
package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.*;
import com.Lucifer.SocialMediaApp.exception.AccessDenied;
import com.Lucifer.SocialMediaApp.exception.ResourceNotFound;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Reel;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.ReelRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReelService {

    private final ReelRepo repo;
    private final UserRepo userRepo;
    private final CloudinaryService cloudinaryService;

    // get reel by id
    public ReelRes findById(Integer id) {
        Reel reel = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Reel not found"));

        return mapToRes(reel);
    }

    // get all reels
    public List<ReelRes> findAll() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    // get my all reels
    public List<ReelRes> getAllOfUser(Authentication auth) {
        int userId = userRepo.findByEmail(auth.getName()).getId();

        return repo.findReelByUserId(userId)
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    // create reels
    @Transactional
    public ReelRes createReel(ReelReq reelReq, Authentication auth) {

        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
        }

        String video = cloudinaryService.uploadFile(reelReq.video(), "reel");

        Reel reel = new Reel();
        reel.setUser(user);
        reel.setCreatedAt(LocalDateTime.now());
        reel.setVideo(video);
        reel.setCaption(reelReq.caption());

        Reel newReel = repo.save(reel);

        return mapToRes(newReel);
    }

    // like reel
    @Transactional
    public ReelRes likeReel(Integer reelId, Authentication auth) {

        User user = userRepo.findByEmail(auth.getName());

        if (user == null) {
            throw new UserNotFound("Username not found");
        }

        Reel reel = repo.findById(reelId)
                .orElseThrow(() -> new ResourceNotFound("Reel not found"));

        if (reel.getLikes().contains(user)) {
            reel.getLikes().remove(user);
        } else {
            reel.getLikes().add(user);
        }

        Reel likedReel = repo.save(reel);

        return mapToRes(likedReel);
    }

    // delete reel
    @Transactional
    public void DeleteReel(Integer id, Authentication auth) {

        Reel reel = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Reel not found"));

        User user = userRepo.findByEmail(auth.getName());

        if (user == null || !reel.getUser().getId().equals(user.getId())) {
            throw new AccessDenied("Access denied");
        }

        repo.delete(reel);
    }

    // helper method
    ReelRes mapToRes(Reel reel) {

        return new ReelRes(
                reel.getId(),
                reel.getVideo(),
                reel.getCaption(),
                new UserRes(
                        reel.getUser().getId(),
                        reel.getUser().getName(),
                        reel.getUser().getProfile_image()
                ),
                reel.getCreatedAt(),

                // likes
                reel.getLikes()
                        .stream()
                        .map(likes -> new UserRes(
                                likes.getId(),
                                likes.getName(),
                                likes.getProfile_image()
                        ))
                        .toList(),

                // comments
                reel.getComments()
                        .stream()
                        .map(comments -> new CommentRes(
                                comments.getId(),
                                comments.getComment(),
                                new UserRes(
                                        comments.getUser().getId(),
                                        comments.getUser().getName(),
                                        comments.getUser().getProfile_image()
                                ),
                                comments.getCommentLikes()
                                        .stream()
                                        .map(commentsLike -> new UserRes(
                                                commentsLike.getId(),
                                                commentsLike.getName(),
                                                commentsLike.getProfile_image()
                                        ))
                                        .toList(),
                                comments.getCreatedAt()
                        ))
                        .toList()
        );
    }
}
