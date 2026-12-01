package com.Lucifer.SocialMediaApp.service;

import com.Lucifer.SocialMediaApp.dto.ProfileResDto;
import com.Lucifer.SocialMediaApp.dto.UserReq;
import com.Lucifer.SocialMediaApp.dto.UserRes;
import com.Lucifer.SocialMediaApp.exception.EmailAlreadyExist;
import com.Lucifer.SocialMediaApp.exception.UserNotFound;
import com.Lucifer.SocialMediaApp.model.Enum.Roles;
import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.ChatRepo;
import com.Lucifer.SocialMediaApp.repo.MessageRepo;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;
    private final MessageRepo messageRepo;
    private final ChatRepo chatRepo;

    // get All users

    public List<UserRes> findAll() {
        return userRepo.findAll()
                .stream()
                .map(this::mapToRes)
                .toList();
    }

    //getById
    public ProfileResDto getById(Integer id) {
        User user = userRepo.findById(id)
                .orElseThrow(()->new UserNotFound("User not found"));
        return mapToProfile(user);
    }

    // getMyProfile
    public ProfileResDto getProfile(Authentication auth) {
        int id= userRepo.findByEmail(auth.getName()).getId();
        User user = userRepo.findById(id)

                .orElseThrow(()->new UserNotFound("User not found"));
        return mapToProfile(user);
    }

    // create user
    public ProfileResDto createUser(UserReq userReq) {
        User user = userRepo.findByEmail(userReq.email());
        if (user != null) {
            throw  new EmailAlreadyExist("Email already exist");
        }
        User newUser = new User();
        newUser.setName(userReq.name());
        newUser.setEmail(userReq.email());
        newUser.setPassword(passwordEncoder.encode(userReq.password()));
        newUser.setRoles(Roles.USER);
        User savedUser= userRepo.save(newUser);
        return mapToProfile(savedUser);
    }

    // update myProfile
    User getUserById(Integer id) {
        return userRepo.findById(id).orElseThrow(()->new UserNotFound("User not found"));
    }
    @Transactional
    public ProfileResDto updateUser(UserReq userReq,Authentication auth) {
        int id= userRepo.findByEmail(auth.getName()).getId();
        User existingUser =getUserById(id);

        if(userReq.name()!=null && !userReq.name().trim().isEmpty()){
            existingUser.setName(userReq.name());
        }

        if (userReq.profile_image()!=null && !userReq.profile_image().isEmpty()) {
            String profile_image= cloudinaryService.uploadFile(userReq.profile_image(), "upload_profile");
            existingUser.setProfile_image(profile_image);
        }

        if(userReq.email()!=null && !userReq.email().trim().isEmpty()){

            User user = userRepo.findByEmail(userReq.email());
            if (user != null) {
                throw  new EmailAlreadyExist("Email already exist");
            }
            existingUser.setEmail(userReq.email());
        }
        User updatedUser = userRepo.save(existingUser);
        return mapToProfile(updatedUser);
    }


    //delet_my_account
    @Transactional
    public void deleteUserAccount(Authentication auth) {
        Integer id= userRepo.findByEmail(auth.getName()).getId();
        messageRepo.deleteMessagesByUserId(id);
        chatRepo.deleteUserFromChats(id);
        userRepo.deleteById(id);
    }

    //delet_Account_By_Admin
    public void deleteByAdmin(Integer id) {
        userRepo.findById(id)
                .orElseThrow(()->new UserNotFound("User not found"));
        userRepo.deleteById(id);
    }

    //follow users
    @Transactional
    public ProfileResDto followUser(Authentication auth,Integer userId) {
        User me = userRepo.findByEmail(auth.getName());
        if (me == null) {
            throw new UserNotFound("User not found");
        }
        User user2 = userRepo
                .findById(userId)
                .orElseThrow(()->new UserNotFound("User not found"));

        if (user2.getFollowers().contains(me) && me.getFollowing().contains(user2)) {
            user2.getFollowers().remove(me);
            me.getFollowing().remove(user2);
        }else {
            user2.getFollowers().add(me);
            me.getFollowing().add(user2);
        }
        userRepo.save(user2);
        userRepo.save(me);
        return mapToProfile(user2);
    }

    //helper_Method
    UserRes mapToRes(User user){
        return new UserRes(
                user.getId(),
                user.getName(),
                user.getProfile_image()
        );
    }
    ProfileResDto mapToProfile(User user){
        return new ProfileResDto(
                user.getId(),
                user.getName(),
                user.getProfile_image(),
                user.getFollowers()
                        .stream()
                        .map(follower -> new UserRes(
                                follower.getId(),
                                follower.getName(),
                                follower.getProfile_image()))
                        .toList(),
                user.getFollowing()
                        .stream()
                        .map(following -> new UserRes(
                                following.getId(),
                                following.getName(),
                                following.getProfile_image()
                        ))
                        .toList()
        );
    }
}
