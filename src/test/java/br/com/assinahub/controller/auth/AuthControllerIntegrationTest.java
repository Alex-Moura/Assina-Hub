package br.com.assinahub.controller.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import br.com.assinahub.AbstractIntegrationTest;
import br.com.assinahub.TestFixtures;
import br.com.assinahub.dto.auth.LoginRequest;
import br.com.assinahub.dto.user.RegisterRequest;
import br.com.assinahub.exception.ErrorMessages;
import br.com.assinahub.repository.auth.RefreshTokenRepository;
import br.com.assinahub.repository.user.UserRepository;
import br.com.assinahub.security.RefreshTokenCookie;
import jakarta.servlet.http.Cookie;
import tools.jackson.databind.json.JsonMapper;

@AutoConfigureMockMvc
@DisplayName("Auth API")
class AuthControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String AUTHORIZATION_HEADER = "Authorization";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void cleanDatabase() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Nested
    @DisplayName("POST /auth/register")
    class Register {

        @Test
        @DisplayName("creates the user without returning the password")
        void createsUser() throws Exception {
            register(TestFixtures.registerRequest())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.name").value(TestFixtures.NAME))
                    .andExpect(jsonPath("$.email").value(TestFixtures.EMAIL))
                    .andExpect(jsonPath("$.createdAt").isNotEmpty())
                    .andExpect(jsonPath("$.password").doesNotExist())
                    .andExpect(jsonPath("$.passwordHash").doesNotExist());
        }

        @Test
        @DisplayName("rejects an email that is already registered")
        void rejectsDuplicatedEmail() throws Exception {
            register(TestFixtures.registerRequest()).andExpect(status().isCreated());

            register(TestFixtures.registerRequest())
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.EMAIL_ALREADY_REGISTERED));
        }

        @Test
        @DisplayName("rejects an invalid payload with one message per field")
        void rejectsInvalidPayload() throws Exception {
            register(new RegisterRequest("", "not-an-email", "123"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.INVALID_DATA))
                    .andExpect(jsonPath("$.fields.length()").value(3));
        }
    }

    @Nested
    @DisplayName("POST /auth/login")
    class Login {

        @Test
        @DisplayName("returns an access token and a protected refresh cookie")
        void returnsTokens() throws Exception {
            register(TestFixtures.registerRequest()).andExpect(status().isCreated());

            MvcResult result = login(TestFixtures.loginRequest())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").isNotEmpty())
                    .andExpect(jsonPath("$.tokenType").value("Bearer"))
                    .andExpect(jsonPath("$.expiresIn").value(900))
                    .andReturn();

            assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE))
                    .contains(RefreshTokenCookie.NAME + "=")
                    .contains("HttpOnly")
                    .contains("Secure")
                    .contains("SameSite=Strict")
                    .contains("Path=/auth");
        }

        @Test
        @DisplayName("rejects a wrong password")
        void rejectsWrongPassword() throws Exception {
            register(TestFixtures.registerRequest()).andExpect(status().isCreated());

            login(TestFixtures.loginRequest(TestFixtures.EMAIL, TestFixtures.WRONG_PASSWORD))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.INVALID_CREDENTIALS));
        }

        @Test
        @DisplayName("rejects an unknown email")
        void rejectsUnknownEmail() throws Exception {
            login(TestFixtures.loginRequest()).andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("POST /auth/refresh")
    class Refresh {

        @Test
        @DisplayName("rotates the refresh token and issues a new access token")
        void rotatesToken() throws Exception {
            Session session = createSession();

            MvcResult rotated = refresh(session.refreshToken())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").isNotEmpty())
                    .andReturn();

            assertThat(refreshCookie(rotated)).isNotEqualTo(session.refreshToken());
            assertThat(accessToken(rotated)).isNotEqualTo(session.accessToken());
            refresh(session.refreshToken()).andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("revokes every session when a rotated token is reused")
        void revokesEverySessionOnReuse() throws Exception {
            Session session = createSession();
            String rotatedToken = refreshCookie(refresh(session.refreshToken()).andReturn());

            refresh(session.refreshToken()).andExpect(status().isUnauthorized());

            refresh(rotatedToken)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.INVALID_REFRESH_TOKEN));
        }

        @Test
        @DisplayName("rejects a request without the refresh cookie")
        void rejectsMissingCookie() throws Exception {
            mockMvc.perform(post("/auth/refresh"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.INVALID_REFRESH_TOKEN));
        }
    }

    @Nested
    @DisplayName("POST /auth/logout")
    class Logout {

        @Test
        @DisplayName("clears the cookie and invalidates the refresh token")
        void clearsCookieAndInvalidatesToken() throws Exception {
            Session session = createSession();

            MvcResult result = mockMvc.perform(post("/auth/logout")
                            .cookie(new Cookie(RefreshTokenCookie.NAME, session.refreshToken())))
                    .andExpect(status().isNoContent())
                    .andReturn();

            assertThat(result.getResponse().getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0");
            refresh(session.refreshToken()).andExpect(status().isUnauthorized());
        }
    }

    @Nested
    @DisplayName("GET /auth/me")
    class Me {

        @Test
        @DisplayName("returns the authenticated user")
        void returnsAuthenticatedUser() throws Exception {
            Session session = createSession();

            mockMvc.perform(get("/auth/me").header(AUTHORIZATION_HEADER, bearer(session.accessToken())))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value(TestFixtures.EMAIL));
        }

        @Test
        @DisplayName("rejects a request without access token")
        void rejectsRequestWithoutToken() throws Exception {
            mockMvc.perform(get("/auth/me"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(ErrorMessages.AUTHENTICATION_REQUIRED));
        }

        @Test
        @DisplayName("rejects a refresh token as authentication")
        void rejectsRefreshTokenAsAuthentication() throws Exception {
            Session session = createSession();

            mockMvc.perform(get("/auth/me")
                            .header(AUTHORIZATION_HEADER, bearer(session.refreshToken())))
                    .andExpect(status().isUnauthorized());
        }
    }

    private Session createSession() throws Exception {
        register(TestFixtures.registerRequest()).andExpect(status().isCreated());
        MvcResult loginResult = login(TestFixtures.loginRequest()).andExpect(status().isOk()).andReturn();
        return new Session(accessToken(loginResult), refreshCookie(loginResult));
    }

    private ResultActions register(RegisterRequest request) throws Exception {
        return mockMvc.perform(post("/auth/register")
                .contentType(APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)));
    }

    private ResultActions login(LoginRequest request) throws Exception {
        return mockMvc.perform(post("/auth/login")
                .contentType(APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(request)));
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(post("/auth/refresh")
                .cookie(new Cookie(RefreshTokenCookie.NAME, refreshToken)));
    }

    private String accessToken(MvcResult result) throws Exception {
        return String.valueOf(body(result).get("accessToken"));
    }

    private String refreshCookie(MvcResult result) {
        String setCookie = result.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).isNotNull();
        String pair = setCookie.split(";", 2)[0];
        return pair.substring(pair.indexOf('=') + 1);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> body(MvcResult result) throws Exception {
        return jsonMapper.readValue(result.getResponse().getContentAsString(), Map.class);
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private record Session(String accessToken, String refreshToken) {
    }
}
