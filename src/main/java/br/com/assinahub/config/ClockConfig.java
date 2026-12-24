package br.com.assinahub.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Fornece o {@link Clock} usado por toda a aplicação.
 *
 * <p>Nenhuma classe deve usar {@code LocalDate.now()} ou {@code Instant.now()} diretamente: o
 * relógio é injetado para que os testes possam fixar a data e o resultado fique reproduzível.
 */
@Configuration
public class ClockConfig {

    public static final String UTC = "UTC";

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
