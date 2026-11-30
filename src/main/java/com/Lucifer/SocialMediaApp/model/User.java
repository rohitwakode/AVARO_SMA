package com.Lucifer.SocialMediaApp.model;

import com.Lucifer.SocialMediaApp.model.Enum.Roles;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name ="users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String email;

    private String profile_image;

    @Enumerated(EnumType.STRING)
    private Roles roles;

    private String password;

    @ElementCollection
    private List<User> followers= new ArrayList<>();

    //we will add users id
    @ElementCollection
    private List<User> following= new ArrayList<>();

    //reset otpp
    private String resetOtp;
    private Long resetOtpExpiredAt;

    //token for reset password
    private String resetToken;
    private Long resetTokenExpiredAt;

}
