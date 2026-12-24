package br.com.assinahub.exception;

/**
 * Lançada quando a requisição está sintaticamente correta, mas viola uma regra de negócio.
 *
 * <p>Vira HTTP 422 no {@link GlobalExceptionHandler}.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
