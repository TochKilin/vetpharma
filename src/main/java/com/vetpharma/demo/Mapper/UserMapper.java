package com.vetpharma.demo.Mapper;

import com.vetpharma.demo.DTO.RequestUser;
import com.vetpharma.demo.DTO.RequestUserProfile;
import com.vetpharma.demo.Model.Role;
import com.vetpharma.demo.Model.User;
import com.vetpharma.demo.Model.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserMapper {
    private final RoleMapper roleMapper;

    public User toEntity(RequestUser request, Set<Role> roles, String encodePassword){
        if (request == null) return null;

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(encodePassword)
                .status(request.getStatus() != null ? request.getStatus() : true)
                .roles(new HashSet<>(roles))
                .build();

        user.setProfile(toProfileEntity(request.getProfile()));
        return user;
    }

    public void updateEntity(User user, RequestUpdate request, Set<Role> roles){

    }

    private UserProfile toProfileEntity(RequestUserProfile request) {
        if (request == null) return null;

        return UserProfile.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .dataOfBirth(request.getDateBirth())
                .gender(request.getGender())
                .avatarUrl(request.getAvatarUrl())
                .build();
    }


}
