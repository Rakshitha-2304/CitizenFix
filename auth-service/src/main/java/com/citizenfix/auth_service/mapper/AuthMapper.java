package com.citizenfix.auth_service.mapper;

import com.citizenfix.auth_service.dto.LoginResponse;
import com.citizenfix.auth_service.dto.RegisterRequest;
import com.citizenfix.auth_service.dto.UserResponse;
import com.citizenfix.auth_service.enums.UserStatus;
import com.citizenfix.auth_service.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthMapper {

    private final UserMapper userMapper;

    public LoginResponse createLoginResponse(User user, String token){
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(86400000L)
                .user(userMapper.userToUserResponse(user))
                .build();
    }

    public LoginResponse createLoginResponse(User user, String token, Long expiresIn){
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(expiresIn)
                .user(userMapper.userToUserResponse(user))
                .build();
    }
}
