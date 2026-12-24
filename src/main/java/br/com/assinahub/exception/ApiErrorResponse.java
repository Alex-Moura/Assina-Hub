package br.com.assinahub.exception;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldMessage> fields) {

    public record FieldMessage(String field, String message) {
    }
}
