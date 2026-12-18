package com.roadresq.user.security;

import com.roadresq.user.entity.Role;

public record AuthPrincipal(Long id, Role role) {
}
