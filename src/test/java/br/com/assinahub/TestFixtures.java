package br.com.assinahub;

import br.com.assinahub.dto.auth.LoginRequest;
import br.com.assinahub.dto.user.RegisterRequest;

public final class TestFixtures {

    public static final String NAME = "Marina Costa";

    public static final String EMAIL = "marina.costa@example.com";

    public static final String OTHER_NAME = "Bruno Lima";

    public static final String OTHER_EMAIL = "bruno.lima@example.com";

    public static final String PASSWORD = "fictional-password-123";

    public static final String WRONG_PASSWORD = "wrong-password-123";

    private TestFixtures() {
    }

    public static RegisterRequest registerRequest() {
        return registerRequest(NAME, EMAIL, PASSWORD);
    }

    public static RegisterRequest registerRequest(String name, String email, String password) {
        return new RegisterRequest(name, email, password);
    }

    public static LoginRequest loginRequest() {
        return loginRequest(EMAIL, PASSWORD);
    }

    public static LoginRequest loginRequest(String email, String password) {
        return new LoginRequest(email, password);
    }
}
