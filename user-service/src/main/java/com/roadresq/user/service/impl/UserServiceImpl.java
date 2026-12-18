package com.roadresq.user.service.impl;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.common.Constants;
import com.roadresq.user.dto.*;
import com.roadresq.user.entity.Role;
import com.roadresq.user.entity.User;
import com.roadresq.user.exception.AccessDeniedException;
import com.roadresq.user.exception.ApiException;
import com.roadresq.user.exception.ResourceAlreadyPresentException;
import com.roadresq.user.exception.ResourceNotFoundException;
import com.roadresq.user.repository.UserRepository;
import com.roadresq.user.service.TokenService;
import com.roadresq.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Override
    @Transactional
    public ApiResponse<Object> registerUser(SignupRequestDto dto) {
        log.info("UserServiceImpl : Inside registerUser()");
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyPresentException("Email already registered");
        }
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new ResourceAlreadyPresentException("Phone already registered");
        }

        User newUser = new User();
        newUser.setName(dto.getName().trim());
        newUser.setEmail(email);
        newUser.setPhone(dto.getPhone());
        newUser.setPassword(passwordEncoder.encode(dto.getPassword()));
        newUser.setRole(Role.CUSTOMER);
        userRepository.save(newUser);

        //here in response you get both access and refresh token
        AuthResponseDto tokens = tokenService.issueTokens(newUser.getUserId(), newUser.getRole(), newUser.getEmail());

        return ApiResponse.builder().message("User registered successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.CREATED.value())
                .success(true)
                .data(tokens)
                .build();
    }


    @Override
    @Transactional
    public ApiResponse<Object> loginUser(LoginRequestDto dto) {
        log.info("UserServiceImpl : Inside loginUser()");

        User user = userRepository.findByEmail(dto.getEmail().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(dto.getPassword(), u.getPassword()))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!user.isEnabled()) {
            throw new AccessDeniedException("Account disabled");
        }

        AuthResponseDto tokens = tokenService.issueTokens(user.getUserId(), user.getRole(), user.getEmail());

        return ApiResponse.builder()
                .message("Login successful")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(tokens)
                .build();
    }

    @Override
    @Transactional
    public ApiResponse<Object> registerProvider(SignupRequestDto dto) {
        log.info("UserServiceImpl : Inside registerProvider()");
        String email = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyPresentException("Email already registered");
        }
        if (userRepository.existsByPhone(dto.getPhone())) {
            throw new ResourceAlreadyPresentException("Phone already registered");
        }

        User newUserProvider = new User();
        newUserProvider.setName(dto.getName().trim());
        newUserProvider.setEmail(email);
        newUserProvider.setPhone(dto.getPhone());
        newUserProvider.setPassword(passwordEncoder.encode(dto.getPassword()));
        newUserProvider.setRole(Role.PROVIDER);
        userRepository.save(newUserProvider);

        //here in response you get both access and refresh token
        AuthResponseDto tokens = tokenService.issueTokens(newUserProvider.getUserId(), newUserProvider.getRole(), newUserProvider.getEmail());
        return ApiResponse.builder().message("Provider registered successfully")
                .status(Constants.SUCCESS).statusCode(HttpStatus.CREATED.value()).success(true).data(tokens).build();
    }

    @Override
    @Transactional
    public ApiResponse<Object> loginProvider(LoginRequestDto dto) {
        User user = userRepository.findByEmail(dto.getEmail().trim().toLowerCase())
                .filter(u -> u.getRole() == Role.PROVIDER && passwordEncoder.matches(dto.getPassword(), u.getPassword()))
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));
        if (!user.isEnabled()) throw new AccessDeniedException("Account disabled");

        AuthResponseDto tokens = tokenService.issueTokens(user.getUserId(), user.getRole(), user.getEmail());
        return ApiResponse.builder().message("Login successful")
                .status(Constants.SUCCESS).statusCode(HttpStatus.OK.value()).success(true).data(tokens).build();
    }


    @Override
    @Transactional(readOnly = true)
    public ApiResponse<Object> getUserProfile(Long userId) {
        log.info("UserServiceImpl : Inside getUserProfile()");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        ProfileResponseDto profile = new ProfileResponseDto(
                user.getUserId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole().name(), null);

        return ApiResponse.builder()
                .message("Profile fetched successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(profile)
                .build();
    }
}
