package com.roadresq.user.service;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.dto.AuthResponseDto;
import com.roadresq.user.dto.RefreshRequestDto;
import com.roadresq.user.entity.ApprovalStatus;
import com.roadresq.user.entity.Role;

/** Access/refresh token lifecycle shared by users and providers. */
public interface TokenService {

    /** Internal helper used by login/register flows; not exposed as an endpoint. */
    AuthResponseDto issueTokens(Long subjectId, Role role, String email);

    ApiResponse<Object> refreshToken(RefreshRequestDto dto);

    ApiResponse<Object> logout(RefreshRequestDto dto);
}
