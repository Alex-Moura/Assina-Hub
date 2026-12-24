package br.com.assinahub.dto.user;

import br.com.assinahub.exception.ErrorMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = ErrorMessages.NAME_REQUIRED)
        @Size(max = 120, message = ErrorMessages.NAME_TOO_LONG)
        String name,

        @NotBlank(message = ErrorMessages.EMAIL_REQUIRED)
        @Email(message = ErrorMessages.EMAIL_INVALID)
        @Size(max = 180, message = ErrorMessages.EMAIL_TOO_LONG)
        String email,

        @NotBlank(message = ErrorMessages.PASSWORD_REQUIRED)
        @Size(min = 8, max = 72, message = ErrorMessages.PASSWORD_INVALID_LENGTH)
        String password) {
}
