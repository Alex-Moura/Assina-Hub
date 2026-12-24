package br.com.assinahub.security;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@DisplayName("JwtService")
class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-with-at-least-32-bytes";

    private static final String OTHER_SECRET = "another-unit-test-secret-with-32-bytes";

    private static final Instant NOW = Instant.parse("2026-01-15T12:00:00Z");

    private static final AuthenticatedUser USER = new AuthenticatedUser(42L, "marina.costa@example.com");

    @Nested
    @DisplayName("generateAccessToken")
    class GenerateAccessToken {

        @Test
        @DisplayName("keeps the user id and email in the token")
        void keepsUserData() {
            JwtService jwtService = jwtService(SECRET, NOW);

            String token = jwtService.generateAccessToken(USER);

            assertThat(jwtService.parseAccessToken(token)).contains(USER);
        }
    }

    @Nested
    @DisplayName("parseAccessToken")
    class ParseAccessToken {

        @Test
        @DisplayName("rejects a token past its expiration")
        void rejectsExpiredToken() {
            String token = jwtService(SECRET, NOW).generateAccessToken(USER);

            JwtService afterExpiration = jwtService(SECRET, NOW.plus(Duration.ofMinutes(16)));

            assertThat(afterExpiration.parseAccessToken(token)).isEmpty();
        }

        @Test
        @DisplayName("rejects a token signed with another secret")
        void rejectsTokenSignedWithAnotherSecret() {
            String token = jwtService(OTHER_SECRET, NOW).generateAccessToken(USER);

            assertThat(jwtService(SECRET, NOW).parseAccessToken(token)).isEmpty();
        }

        @Test
        @DisplayName("rejects a signed token that is not an access token")
        void rejectsNonAccessToken() {
            SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(UTF_8));
            String refreshJwt = Jwts.builder()
                    .subject("42")
                    .claim("email", USER.email())
                    .claim("token_type", "refresh")
                    .issuedAt(Date.from(NOW))
                    .expiration(Date.from(NOW.plus(Duration.ofDays(7))))
                    .signWith(key)
                    .compact();

            assertThat(jwtService(SECRET, NOW).parseAccessToken(refreshJwt)).isEmpty();
        }

        @Test
        @DisplayName("rejects a malformed token")
        void rejectsMalformedToken() {
            assertThat(jwtService(SECRET, NOW).parseAccessToken("not-a-jwt")).isEmpty();
        }
    }

    private static JwtService jwtService(String secret, Instant now) {
        AuthProperties properties = new AuthProperties(secret, Duration.ofMinutes(15), Duration.ofDays(7));
        return new JwtService(properties, Clock.fixed(now, ZoneOffset.UTC));
    }
}
