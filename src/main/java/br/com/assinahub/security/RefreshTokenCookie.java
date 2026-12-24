package br.com.assinahub.security;

import java.time.Duration;

import org.springframework.http.ResponseCookie;

public final class RefreshTokenCookie {

    public static final String NAME = "refresh_token";

    private static final String PATH = "/auth";

    private RefreshTokenCookie() {
    }

    public static ResponseCookie of(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path(PATH)
                .maxAge(maxAge)
                .build();
    }

    public static ResponseCookie expired() {
        return of("", Duration.ZERO);
    }
}
