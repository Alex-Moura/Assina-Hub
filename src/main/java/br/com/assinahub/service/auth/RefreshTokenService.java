package br.com.assinahub.service.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.assinahub.exception.ErrorMessages;
import br.com.assinahub.exception.UnauthorizedException;
import br.com.assinahub.model.auth.RefreshToken;
import br.com.assinahub.model.user.User;
import br.com.assinahub.repository.auth.RefreshTokenRepository;
import br.com.assinahub.security.AuthProperties;
import br.com.assinahub.security.AuthenticatedUser;

@Service
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthProperties authProperties;
    private final Clock clock;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, AuthProperties authProperties,
            Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authProperties = authProperties;
        this.clock = clock;
    }

    @Transactional
    public IssuedRefreshToken issue(User user) {
        String rawToken = generateRawToken();
        Instant expiresAt = Instant.now(clock).plus(authProperties.refreshTokenTtl());
        refreshTokenRepository.save(RefreshToken.issue(user, sha256(rawToken), expiresAt));
        return new IssuedRefreshToken(new AuthenticatedUser(user.getId(), user.getEmail()), rawToken, expiresAt);
    }

    // Reuse of a revoked token means it leaked: every session of that user is revoked, so the
    // revocation must be committed even though the request fails with 401.
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public IssuedRefreshToken rotate(String rawRefreshToken) {
        RefreshToken current = refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .orElseThrow(() -> new UnauthorizedException(ErrorMessages.INVALID_REFRESH_TOKEN));
        if (current.isRevoked()) {
            refreshTokenRepository.revokeAllByUserId(current.getUser().getId());
            throw new UnauthorizedException(ErrorMessages.INVALID_REFRESH_TOKEN);
        }
        if (current.isExpired(Instant.now(clock))) {
            throw new UnauthorizedException(ErrorMessages.INVALID_REFRESH_TOKEN);
        }
        current.revoke();
        return issue(current.getUser());
    }

    @Transactional
    public void revoke(String rawRefreshToken) {
        refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken)).ifPresent(RefreshToken::revoke);
    }

    private String generateRawToken() {
        byte[] randomBytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
