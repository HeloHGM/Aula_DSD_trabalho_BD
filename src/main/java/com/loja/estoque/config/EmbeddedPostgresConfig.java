package com.loja.estoque.config;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.io.IOException;

/**
 * Inicia um PostgreSQL <strong>real</strong>, embarcado, no startup da aplicação.
 *
 * <p>Quando o usuário roda <code>mvn spring-boot:run</code> pela primeira vez,
 * o binário do PostgreSQL (~30 MB) é baixado pela dependência
 * {@code io.zonky.test:embedded-postgres} e extraído para um diretório temporário.
 * Em execuções seguintes ele é reaproveitado do cache.</p>
 *
 * <p>O processo Postgres escuta em uma porta livre escolhida automaticamente —
 * por isso nenhuma configuração de URL/usuário/senha é necessária. O JPA usa
 * o {@link DataSource} exposto aqui.</p>
 */
@Configuration
public class EmbeddedPostgresConfig {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedPostgresConfig.class);

    /**
     * Porta fixa para que clientes externos (DataGrip, DBeaver, psql) possam
     * configurar a conexão uma vez e reusar. Escolhida fora do range padrão
     * (5432) para evitar conflito com um PostgreSQL instalado na máquina.
     */
    private static final int PORT = 54329;

    @Bean(destroyMethod = "close")
    public EmbeddedPostgres embeddedPostgres() throws IOException {
        EmbeddedPostgres pg = EmbeddedPostgres.builder()
                .setPort(PORT)
                .start();
        log.info("┌─────────────────────────────────────────────────────────────");
        log.info("│ PostgreSQL embarcado pronto");
        log.info("│   URL JDBC : jdbc:postgresql://localhost:{}/postgres", pg.getPort());
        log.info("│   Usuário  : postgres");
        log.info("│   Senha    : (vazia)");
        log.info("│   Database : postgres");
        log.info("└─────────────────────────────────────────────────────────────");
        return pg;
    }

    @Bean
    @Primary
    public DataSource dataSource(EmbeddedPostgres pg) {
        return pg.getPostgresDatabase();
    }
}
