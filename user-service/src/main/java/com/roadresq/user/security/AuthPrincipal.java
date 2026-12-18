package com.roadresq.user.security;

import com.roadresq.user.entity.Role;

public record AuthPrincipal(Long userId, Role role) {
}
