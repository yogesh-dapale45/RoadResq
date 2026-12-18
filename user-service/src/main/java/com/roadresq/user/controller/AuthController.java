package com.roadresq.user.controller;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.dto.LoginRequestDto;
import com.roadresq.user.dto.RefreshRequestDto;
import com.roadresq.user.dto.SignupRequestDto;
import com.roadresq.user.service.TokenService;
import com.roadresq.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    @Autowired
    private  UserService userService;

    @Autowired
    private  TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Object>> registerUser(@Valid @RequestBody SignupRequestDto dto) {
        log.info("AuthController : Inside registerUser()");
        return new ResponseEntity<>(userService.registerUser(dto), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Object>> loginUser(@Valid @RequestBody LoginRequestDto dto) {
        log.info("AuthController : Inside loginUser()");
        return new ResponseEntity<>(userService.loginUser(dto), HttpStatus.OK);
    }

    @PostMapping("/provider/register")
    public ResponseEntity<ApiResponse<Object>> registerProvider(@Valid @RequestBody SignupRequestDto dto) {
        log.info("AuthController : Inside registerProvider()");
        return new ResponseEntity<>(userService.registerProvider(dto), HttpStatus.OK);
    }

    @PostMapping("/provider/login")
    public ResponseEntity<ApiResponse<Object>> loginProvider(@Valid @RequestBody LoginRequestDto dto) {
        log.info("AuthController : Inside loginProvider()");
        return new ResponseEntity<>(userService.loginProvider(dto), HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<Object>> refreshToken(@Valid @RequestBody RefreshRequestDto dto) {
        log.info("AuthController : Inside refreshToken()");
        return new ResponseEntity<>(tokenService.refreshToken(dto), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Object>> logout(@Valid @RequestBody RefreshRequestDto dto) {
        log.info("AuthController : Inside logout()");
        return new ResponseEntity<>(tokenService.logout(dto), HttpStatus.OK);
    }
}