package br.com.assinahub.exception;

/**
 * Mensagens de erro da aplicação. Centralizadas aqui para não espalhar texto pelo código.
 */
public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static final String DADOS_INVALIDOS = "Dados inválidos";

    public static final String CORPO_INVALIDO = "Corpo da requisição inválido";

    public static final String ERRO_INTERNO = "Erro interno inesperado";

    public static final String RECURSO_NAO_ENCONTRADO = "Recurso não encontrado";
}
