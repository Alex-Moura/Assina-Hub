package br.com.assinahub;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Base dos testes de integração.
 *
 * <p>Sobe um PostgreSQL real via Testcontainers e o Spring Boot é apontado para ele pelo
 * {@code @ServiceConnection} — não há H2 em nenhum perfil de teste.
 */
@SpringBootTest
@Testcontainers
public abstract class AbstractIntegrationTest {

    static final String POSTGRES_IMAGE = "postgres:17-alpine";

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(POSTGRES_IMAGE);
}
