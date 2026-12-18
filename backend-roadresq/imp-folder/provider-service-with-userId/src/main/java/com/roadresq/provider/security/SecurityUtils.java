package com.roadresq.provider.security;

import com.roadresq.provider.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * The JWT is already verified once, for every request, by JwtAuthFilter before any controller runs.
 * Controllers therefore never re-check it; they only need to know WHO is calling.
 * This is the single place that answers that, so no controller needs @AuthenticationPrincipal.
 * (Role checks stay on the controller as @PreAuthorize.)
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /** The authenticated caller, or 401 if there is none. */
    public static AuthPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthPrincipal principal) {
            return principal;
        }
        throw new UnauthorizedException("Unauthorized: missing, invalid or expired token");
    }

    public static Long currentUserId() {
        return currentUser().id();
    }
}
