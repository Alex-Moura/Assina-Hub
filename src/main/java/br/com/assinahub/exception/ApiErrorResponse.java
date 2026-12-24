package br.com.assinahub.exception;

import java.time.Instant;
import java.util.List;

/**
 * Corpo de erro devolvido por toda a API.
 *
 * @param timestamp momento do erro, em UTC
 * @param status código HTTP
 * @param error descrição curta do código HTTP
 * @param message mensagem legível para o cliente
 * @param path caminho da requisição que falhou
 * @param fields erros por campo, quando houver validação de entrada
 */
public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldMessage> fields) {

    /**
     * Erro de validação de um campo específico.
     */
    public record FieldMessage(String field, String message) {
    }
}
