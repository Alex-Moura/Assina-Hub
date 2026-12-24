package br.com.assinahub;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Application context")
class AssinahubApplicationTests extends AbstractIntegrationTest {

    @Test
    @DisplayName("loads with PostgreSQL and applied migrations")
    void contextLoads() {
    }
}
