package br.com.assinahub.service.auth;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import br.com.assinahub.model.auth.RefreshToken;
import br.com.assinahub.model.user.User;
import br.com.assinahub.repository.auth.RefreshTokenRepository;
import br.com.assinahub.security.AuthProperties;
import br.com.assinahub.exception.UnauthorizedException;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenService")
class RefreshTokenServiceTest {

    private static final Long USER_ID = 42L;

    private static final Instant NOW = Instant.parse("2026-01-15T12:00:00Z");

    private static final Duration REFRESH_TTL = Duration.ofDays(7);

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private final User user = User.create("Marina Costa", "marina.costa@example.com", "hash");

    private RefreshTokenService refreshTokenService;

    @BeforeEach
    void setUp() {
        AuthProperties properties = new AuthProperties("unit-test-secret-with-at-least-32-bytes",
                Duration.ofMinutes(15), REFRESH_TTL);
        refreshTokenService = new RefreshTokenService(refreshTokenRepository, properties,
                Clock.fixed(NOW, ZoneOffset.UTC));
        ReflectionTestUtils.setField(user, "id", USER_ID);
    }

    @Nested
    @DisplayName("issue")
    class Issue {

        @Test
        @DisplayName("stores only the SHA-256 hash of the token")
        void storesOnlyTheHash() {
            IssuedRefreshToken issued = refreshTokenService.issue(user);

            RefreshToken saved = capturedSavedToken();
            assertThat(saved.getTokenHash()).hasSize(64).isEqualTo(sha256(issued.token()));
            assertThat(saved.getTokenHash()).isNotEqualTo(issued.token());
            assertThat(saved.getExpiresAt()).isEqualTo(NOW.plus(REFRESH_TTL));
            assertThat(saved.isRevoked()).isFalse();
            assertThat(issued.user().id()).isEqualTo(USER_ID);
        }
    }

    @Nested
    @DisplayName("rotate")
    class Rotate {

        @Test
        @DisplayName("revokes the current token and issues a new one")
        void revokesCurrentAndIssuesNew() {
            RefreshToken current = RefreshToken.issue(user, "stored-hash", NOW.plus(Duration.ofDays(3)));
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(current));

            IssuedRefreshToken issued = refreshTokenService.rotate("current-raw-token");

            assertThat(current.isRevoked()).isTrue();
            assertThat(issued.token()).isNotEqualTo("current-raw-token");
            assertThat(capturedSavedToken().getTokenHash()).isEqualTo(sha256(issued.token()));
        }

        @Test
        @DisplayName("revokes every session when a revoked token is reused")
        void revokesAllSessionsOnReuse() {
            RefreshToken reused = RefreshToken.issue(user, "stored-hash", NOW.plus(Duration.ofDays(3)));
            reused.revoke();
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(reused));

            assertThatThrownBy(() -> refreshTokenService.rotate("reused-raw-token"))
                    .isInstanceOf(UnauthorizedException.class);

            verify(refreshTokenRepository).revokeAllByUserId(USER_ID);
            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("rejects an expired token")
        void rejectsExpiredToken() {
            RefreshToken expired = RefreshToken.issue(user, "stored-hash", NOW.minusSeconds(1));
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(expired));

            assertThatThrownBy(() -> refreshTokenService.rotate("expired-raw-token"))
                    .isInstanceOf(UnauthorizedException.class);

            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("rejects an unknown token")
        void rejectsUnknownToken() {
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

            assertThatThrownBy(() -> refreshTokenService.rotate("unknown-raw-token"))
                    .isInstanceOf(UnauthorizedException.class);

            verify(refreshTokenRepository, never()).revokeAllByUserId(any());
        }
    }

    @Nested
    @DisplayName("revoke")
    class Revoke {

        @Test
        @DisplayName("marks the token as revoked")
        void marksTokenAsRevoked() {
            RefreshToken current = RefreshToken.issue(user, "stored-hash", NOW.plus(Duration.ofDays(3)));
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.of(current));

            refreshTokenService.revoke("current-raw-token");

            assertThat(current.isRevoked()).isTrue();
        }

        @Test
        @DisplayName("ignores an unknown token")
        void ignoresUnknownToken() {
            when(refreshTokenRepository.findByTokenHash(anyString())).thenReturn(Optional.empty());

            refreshTokenService.revoke("unknown-raw-token");

            verify(refreshTokenRepository, never()).save(any());
        }
    }

    private RefreshToken capturedSavedToken() {
        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(captor.capture());
        return captor.getValue();
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
