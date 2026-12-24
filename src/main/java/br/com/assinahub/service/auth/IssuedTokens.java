package br.com.assinahub.service.auth;

import java.time.Duration;

public record IssuedTokens(String accessToken, String refreshToken, Duration refreshTokenTtl) {
}
