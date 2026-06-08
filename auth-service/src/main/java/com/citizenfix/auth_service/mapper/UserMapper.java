package com.citizenfix.auth_service.mapper;

import com.citizenfix.auth_service.dto.RegisterRequest;
import com.citizenfix.auth_service.dto.UserResponse;
import com.citizenfix.auth_service.enums.UserStatus;
import com.citizenfix.auth_service.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.citizenfix.auth_service.dto.UpdateProfileRequest;

@Component
@RequiredArgsConstructor
public class UserMapper {
    private final PasswordEncoder passwordEncoder;

    //converting registerrequest to user entity
    public User registerRequestToUser(RegisterRequest request){
        return User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .phone(request.getPhone())
                .role(request.getRole())
                .category(request.getCategory())
                .assignedWard(request.getAssignedWard())
                .status(UserStatus.ACTIVE)
                .build();
    }


    //converting user entity to userresponse dto
    public UserResponse userToUserResponse(User user){
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .assignedWard(user.getAssignedWard())
                .role(user.getRole())
                .category(user.getCategory())
                .status(user.getStatus())
                .build();
    }


    //so, this is used whenever we want to update it takes user response to convert into entity
    public void updateUserFromResponse(UserResponse response,User user){
        if(response.getName()!=null && !response.getName().isBlank()){
            user.setName(response.getName());
        }
        if(response.getEmail()!=null && !response.getEmail().isBlank()){
            user.setEmail(response.getEmail());
        }
        if(response.getPhone()!=null && !response.getPhone().isBlank()){
            user.setPhone(response.getPhone());
        }
    }

    public void updateUserFromRequest(UpdateProfileRequest request, User user) {
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setPhone(request.getPhone());
        }
    }


    //converts user to userresponse with sensitive data excluded
    public UserResponse userToPublicUserResponse(User user){
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .category(user.getCategory())
                .assignedWard(user.getAssignedWard())
                .build();
    }
}
