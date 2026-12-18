package com.roadresq.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {

    private String accessToken;
    private String refreshToken;
//    private String tokenType;
//    private long expiresInSeconds;
//    private Long id;
//    private String name;
//    private String role;
//    private String approvalStatus;
}