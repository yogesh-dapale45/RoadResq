package com.roadresq.user.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.common.Constants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/** Returns 401 as JSON when the token is missing, invalid or expired. */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ApiResponse<Object> body = ApiResponse.builder()
                .message("Unauthorized: missing, invalid or expired token")
                .status(Constants.FAILED)
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .success(false)
                .data(null)
                .build();
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
