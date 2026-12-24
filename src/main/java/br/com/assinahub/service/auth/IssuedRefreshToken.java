package br.com.assinahub.service.auth;

import br.com.assinahub.security.AuthenticatedUser;

public record IssuedRefreshToken(AuthenticatedUser user, String token, java.time.Instant expiresAt) {
}
