package com.roadresq.user.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponseDto {

    private Long userId;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String approvalStatus;
}