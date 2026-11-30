package com.Lucifer.SocialMediaApp.security;

import com.Lucifer.SocialMediaApp.model.User;
import com.Lucifer.SocialMediaApp.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailService implements UserDetailsService {

    private final UserRepo userRepo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        User user= userRepo.findByEmail(username);
        if(user==null){
            throw new UsernameNotFoundException(username);
        }

        return new UserPrinciples(user);
    }
}
