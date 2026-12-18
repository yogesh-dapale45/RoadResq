package com.roadresq.user.service;

import com.roadresq.user.common.ApiResponse;
import com.roadresq.user.dto.LoginRequestDto;
import com.roadresq.user.dto.SignupRequestDto;

public interface UserService {

    ApiResponse<Object> registerUser(SignupRequestDto dto);

    ApiResponse<Object> loginUser(LoginRequestDto dto);

    ApiResponse<Object> getUserProfile(Long userId);

    ApiResponse<Object> registerProvider(SignupRequestDto dto);

    public ApiResponse<Object> loginProvider(LoginRequestDto dto);
}
