package com.roadresq.user.controller;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.security.AuthPrincipal;
import com.roadresq.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','PROVIDER')")
    public ResponseEntity<ApiResponse<Object>> getMyProfile(@AuthenticationPrincipal AuthPrincipal principal) {
        log.info("UserController : Inside getMyProfile()");
        return new ResponseEntity<>(userService.getUserProfile(principal.userId()), HttpStatus.OK);
    }
}
