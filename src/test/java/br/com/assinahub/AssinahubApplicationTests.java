package br.com.assinahub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Contexto da aplicação")
class AssinahubApplicationTests extends AbstractIntegrationTest {

    @Test
    @DisplayName("carrega com banco PostgreSQL e migrations aplicadas")
    void contextLoads() {
    }
}
