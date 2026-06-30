package com.enterprisebank.api.auth;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMinutes,
        String username,
        List<String> roles
) {
}
