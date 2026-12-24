package br.com.assinahub;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "assinahub.auth.jwt-secret=" + AbstractIntegrationTest.JWT_SECRET)
@Testcontainers
public abstract class AbstractIntegrationTest {

    static final String JWT_SECRET = "integration-test-secret-with-at-least-32-bytes";

    private static final String POSTGRES_IMAGE = "postgres:17-alpine";

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(POSTGRES_IMAGE);
}
