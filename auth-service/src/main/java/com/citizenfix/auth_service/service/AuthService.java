package com.citizenfix.auth_service.service;

import com.citizenfix.auth_service.dto.*;
import com.citizenfix.auth_service.enums.Role;
import com.citizenfix.auth_service.enums.UserStatus;
import com.citizenfix.auth_service.exception.BadRequestException;
import com.citizenfix.auth_service.exception.ResourceNotFoundException;
import com.citizenfix.auth_service.exception.UnauthorizedException;
import com.citizenfix.auth_service.exception.UserAlreadyExistsException;
import com.citizenfix.auth_service.mapper.AuthMapper;
import com.citizenfix.auth_service.mapper.UserMapper;
import com.citizenfix.auth_service.model.User;
import com.citizenfix.auth_service.repository.UserRepository;
import com.citizenfix.auth_service.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;
    private final AuthMapper authMapper;
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    return new UnauthorizedException("Invalid username or password");
                });
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new UnauthorizedException("Invalid username or password");
        }

        validateUserStatus(user);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        String token=jwtUtil.generateToken(user.getUsername(), user.getRole().name(), user.getId());

        return authMapper.createLoginResponse(user, token);
    }

    @Transactional
    public UserResponse register(RegisterRequest request){
        if(userRepository.existsByUsername(request.getUsername())){
            throw new UserAlreadyExistsException("Username already exists");
        }
        if(userRepository.existsByEmail(request.getEmail())){
            throw new UserAlreadyExistsException("Email already exists");
        }
        if(userRepository.existsByPhone(request.getPhone())){
            throw new UserAlreadyExistsException("User with this phone number already exists");
        }

        User user=userMapper.registerRequestToUser(request);
        User savedUser=userRepository.save(user);
        return userMapper.userToUserResponse(savedUser);
    }

    @Transactional
    public UserResponse changePassword(Long userId, ChangePasswordRequest request){
        User user=userRepository.findById(userId)
                .orElseThrow(()->{
                    return new ResourceNotFoundException("User not found");
                });

        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if(!user.getUsername().equals(currentUsername)){
            throw new UnauthorizedException("You can only change your own password");
        }

        if(!passwordEncoder.matches(request.getOldPassword(), user.getPassword())){
            throw new UnauthorizedException("Old password is incorrect");
        }
        if(request.getOldPassword().equals(request.getNewPassword())){
            throw new BadRequestException("New Passsword must be different from old password");
        }
        if(!request.getNewPassword().equals(request.getConfirmPassword())){
            throw new BadRequestException("New Passwords do not match");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        User updatedUser=userRepository.save(user);
        return userMapper.userToUserResponse(updatedUser);
    }

    public void resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        
        if (user.getStatus() == UserStatus.ACTIVE) {
            throw new BadRequestException("Account is already active");
        }
        
        // TODO: Generate verification token and send email
        // Example: String token = UUID.randomUUID().toString();
        // emailService.sendVerificationEmail(user.getEmail(), token);
    }

    @Transactional
    public void verifyEmail(String token) {
        // TODO: Validate token and find user
        // User user = tokenRepository.findByToken(token).getUser();
        // user.setStatus(UserStatus.ACTIVE);
        // userRepository.save(user);
    }

    private void validateUserStatus(User user){
        if(user.getStatus()== UserStatus.SUSPENDED){
            throw new BadRequestException("Your account has been suspended. Contact administrator");
        }
        if(user.getStatus()==UserStatus.INACTIVE){
            throw new BadRequestException("Your account is inactive. Please verify your email.");
        }
    }

}
