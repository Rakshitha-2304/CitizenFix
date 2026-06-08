package com.citizenfix.auth_service.service;

import com.citizenfix.auth_service.dto.UserResponse;
import com.citizenfix.auth_service.exception.ResourceNotFoundException;
import com.citizenfix.auth_service.exception.UserAlreadyExistsException;
import com.citizenfix.auth_service.mapper.AuthMapper;
import com.citizenfix.auth_service.mapper.UserMapper;
import com.citizenfix.auth_service.model.User;
import com.citizenfix.auth_service.repository.UserRepository;
import com.citizenfix.auth_service.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.citizenfix.auth_service.exception.UnauthorizedException;
import com.citizenfix.auth_service.enums.Role;
import org.springframework.security.core.context.SecurityContextHolder;

import com.citizenfix.auth_service.dto.UpdateProfileRequest;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse getProfile(Long userId){
        User user=userRepository.findById(userId)
                .orElseThrow(()->{
                    return new ResourceNotFoundException("User not found");
                });
        
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UnauthorizedException("Unauthorized"));

        if(!user.getUsername().equals(currentUsername) && currentUser.getRole() != Role.ADMIN){
            throw new UnauthorizedException("You can only access your own profile");
        }
        return userMapper.userToUserResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request){
        User user=userRepository.findById(userId)
                .orElseThrow(()->{
                    return new ResourceNotFoundException("User not found");
                });

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if(!user.getUsername().equals(currentUsername)){
            throw new UnauthorizedException("You can only update your own profile");
        }

        if(request.getEmail()!=null&&!request.getEmail().isBlank()&&!user.getEmail().equals(request.getEmail()) && userRepository.existsByEmail(request.getEmail())){
            throw new UserAlreadyExistsException("Email already in use");
        }
        if (request.getPhone() != null && !request.getPhone().isBlank() &&
                !user.getPhone().equals(request.getPhone()) &&
                userRepository.existsByPhone(request.getPhone())) {
            throw new UserAlreadyExistsException("Phone already in use");
        }
        userMapper.updateUserFromRequest(request, user);
        User updatedUser = userRepository.save(user);
        return userMapper.userToUserResponse(updatedUser);
    }
}
