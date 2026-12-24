package br.com.assinahub.dto.auth;

import br.com.assinahub.exception.ErrorMessages;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = ErrorMessages.EMAIL_REQUIRED)
        String email,

        @NotBlank(message = ErrorMessages.PASSWORD_REQUIRED)
        String password) {
}
