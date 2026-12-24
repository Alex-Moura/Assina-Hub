package br.com.assinahub.service.auth;

import org.springframework.stereotype.Service;

import br.com.assinahub.dto.auth.LoginRequest;
import br.com.assinahub.dto.user.RegisterRequest;
import br.com.assinahub.dto.user.UserResponse;
import br.com.assinahub.exception.ErrorMessages;
import br.com.assinahub.exception.UnauthorizedException;
import br.com.assinahub.model.user.User;
import br.com.assinahub.security.AuthProperties;
import br.com.assinahub.security.AuthenticatedUser;
import br.com.assinahub.security.JwtService;
import br.com.assinahub.service.user.UserService;

@Service
public class AuthService {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final AuthProperties authProperties;

    public AuthService(UserService userService, RefreshTokenService refreshTokenService, JwtService jwtService,
            AuthProperties authProperties) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.authProperties = authProperties;
    }

    public UserResponse register(RegisterRequest request) {
        return userService.register(request);
    }

    public IssuedTokens authenticate(LoginRequest request) {
        User user = userService.authenticate(request.email(), request.password());
        return issueTokens(refreshTokenService.issue(user));
    }

    public IssuedTokens refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException(ErrorMessages.INVALID_REFRESH_TOKEN);
        }
        return issueTokens(refreshTokenService.rotate(rawRefreshToken));
    }

    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenService.revoke(rawRefreshToken);
        }
    }

    private IssuedTokens issueTokens(IssuedRefreshToken refreshToken) {
        AuthenticatedUser user = refreshToken.user();
        String accessToken = jwtService.generateAccessToken(user);
        return new IssuedTokens(accessToken, refreshToken.token(), authProperties.refreshTokenTtl());
    }
}
