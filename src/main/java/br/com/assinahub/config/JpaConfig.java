package br.com.assinahub.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Ativa o preenchimento automático dos campos de auditoria de {@code BaseEntity}.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
