package com.ifocus.ifocus.config;

import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Impede que o backend suba em producao (perfil "prod") com configuracao insegura
 * ou com armazenamento temporario. Se algo estiver errado, a aplicacao NAO inicia
 * e a mensagem de erro diz exatamente o que corrigir.
 */
@Component
@Profile("prod")
public class ProductionSafetyCheck {

    private static final Logger logger = LoggerFactory.getLogger(ProductionSafetyCheck.class);
    private static final String TEST_SECRET = "ifocus-integration-test-signing-key-0001";

    public ProductionSafetyCheck(
            @Value("${IFOCUS_JWT_SECRET:}") String jwtSecret,
            @Value("${spring.datasource.url}") String datasourceUrl,
            @Value("${spring.jpa.hibernate.ddl-auto:none}") String ddlAuto) {

        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "Producao exige IFOCUS_JWT_SECRET definido com pelo menos 32 caracteres "
                            + "(gere com: openssl rand -base64 48).");
        }
        if (TEST_SECRET.equals(jwtSecret)) {
            throw new IllegalStateException("IFOCUS_JWT_SECRET nao pode ser a chave usada nos testes.");
        }
        if (datasourceUrl == null || !datasourceUrl.startsWith("jdbc:h2:file:")) {
            throw new IllegalStateException(
                    "Producao exige H2 em arquivo persistente (jdbc:h2:file:...). URL atual nao e persistente.");
        }
        if (ddlAuto != null && ddlAuto.toLowerCase().startsWith("create")) {
            throw new IllegalStateException(
                    "IFOCUS_DDL_AUTO=" + ddlAuto + " apagaria as tabelas. Use 'update' em producao.");
        }

        logger.info("Verificacoes de producao OK (JWT definido, banco em arquivo, ddl-auto={}).", ddlAuto);
    }
}
