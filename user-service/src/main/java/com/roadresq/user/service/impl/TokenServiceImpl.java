package com.roadresq.user.service.impl;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.common.Constants;
import com.roadresq.user.dto.AuthResponseDto;
import com.roadresq.user.dto.RefreshRequestDto;
import com.roadresq.user.entity.*;
import com.roadresq.user.exception.AccessDeniedException;
import com.roadresq.user.exception.ApiException;
import com.roadresq.user.exception.ResourceNotFoundException;
import com.roadresq.user.repository.RefreshTokenRepository;
import com.roadresq.user.repository.UserRepository;
import com.roadresq.user.security.JwtService;
import com.roadresq.user.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Slf4j
@Service
public class TokenServiceImpl implements TokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final long refreshTtlMinutes;

    @Value("${jwt.session-max-hours:12}") long sessionMaxHours;

    public TokenServiceImpl(UserRepository userRepository,
                            RefreshTokenRepository refreshTokenRepository,
                            JwtService jwtService,
                            @Value("${jwt.refresh-ttl-minutes:30}") long refreshTtlMinutes){
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.refreshTtlMinutes = refreshTtlMinutes;
    }

    @Override
    @Transactional
    public AuthResponseDto issueTokens(Long subjectId, Role role, String email) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshToken entity = new RefreshToken();
        entity.setTokenHash(hash(rawRefreshToken));
        entity.setSubjectId(subjectId);
        entity.setRole(role);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(refreshTtlMinutes));
        entity.setSessionStartedAt(LocalDateTime.now());
        refreshTokenRepository.save(entity);

        return new AuthResponseDto(jwtService.generateAccessToken(subjectId, role, email), rawRefreshToken);
    }

    /** Rotation: the presented refresh token is revoked and a new pair is issued. */
    @Override
    @Transactional
    public ApiResponse<Object> refreshToken(RefreshRequestDto dto) {
        log.info("TokenServiceImpl : Inside refreshToken()");

        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(dto.getRefreshToken()))
                .filter(t -> !t.isRevoked() && t.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid or expired refresh token"));
        stored.setRevoked(true);
        LocalDateTime sessionStart = stored.getSessionStartedAt() != null ? stored.getSessionStartedAt() : LocalDateTime.now();
        if (sessionStart.plusHours(sessionMaxHours).isBefore(LocalDateTime.now())) {
            throw new AccessDeniedException("Your session has expired. Please log in again");
        }
        //change this exception name

        AuthResponseDto tokens;
        if (stored.getRole() == Role.PROVIDER) {
            User user = userRepository.findById(stored.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            if (!user.isEnabled()) throw new AccessDeniedException("Account disabled");
            tokens = issueTokens(user.getUserId(), user.getRole(), user.getEmail());
        } else {
            User user = userRepository.findById(stored.getSubjectId())
                    .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account not found"));
            if (!user.isEnabled()) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Account disabled");
            }
            tokens = issueTokens(user.getUserId(), user.getRole(), user.getEmail());

        }
        carrySessionStart(tokens.getRefreshToken(), sessionStart);

        return ApiResponse.builder()
                .message("Token refreshed successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(tokens)
                .build();
    }
    //helper method
    private void carrySessionStart(String rawRefreshToken, LocalDateTime sessionStart) {
        refreshTokenRepository.findByTokenHash(hash(rawRefreshToken))
                .ifPresent(token -> token.setSessionStartedAt(sessionStart));
    }



    @Override
    @Transactional
    public ApiResponse<Object> logout(RefreshRequestDto dto) {
        log.info("TokenServiceImpl : Inside logout()");
        refreshTokenRepository.findByTokenHash(hash(dto.getRefreshToken())).ifPresent(t -> t.setRevoked(true));
        return ApiResponse.builder()
                .message("Logged out successfully")
                .status(Constants.SUCCESS)
                .statusCode(HttpStatus.OK.value())
                .success(true)
                .data(null)
                .build();
    }

    private static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
