package br.com.assinahub.exception;

/**
 * Lançada quando o recurso pedido não existe ou não pertence ao usuário autenticado.
 *
 * <p>Os dois casos devolvem 404 de propósito: responder 403 confirmaria a existência do recurso
 * de outro usuário.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
