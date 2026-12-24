package br.com.assinahub.exception;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static final String INVALID_DATA = "Invalid data";

    public static final String INVALID_BODY = "Invalid request body";

    public static final String UNEXPECTED_ERROR = "Unexpected internal error";

    public static final String RESOURCE_NOT_FOUND = "Resource not found";

    public static final String CONFLICT = "Request conflicts with existing data";

    public static final String EMAIL_ALREADY_REGISTERED = "Email already registered";

    public static final String INVALID_CREDENTIALS = "Invalid email or password";

    public static final String INVALID_REFRESH_TOKEN = "Invalid refresh token";

    public static final String AUTHENTICATION_REQUIRED = "Authentication required";

    public static final String ACCESS_DENIED = "Access denied";

    public static final String NAME_REQUIRED = "Name is required";

    public static final String NAME_TOO_LONG = "Name must have at most 120 characters";

    public static final String EMAIL_REQUIRED = "Email is required";

    public static final String EMAIL_INVALID = "Email must be valid";

    public static final String EMAIL_TOO_LONG = "Email must have at most 180 characters";

    public static final String PASSWORD_REQUIRED = "Password is required";

    public static final String PASSWORD_INVALID_LENGTH = "Password must have between 8 and 72 characters";
}
