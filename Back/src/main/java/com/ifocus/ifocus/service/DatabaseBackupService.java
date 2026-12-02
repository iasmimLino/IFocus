package com.ifocus.ifocus.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Backup agendado do H2 em arquivo usando o comando nativo "BACKUP TO", que gera um .zip
 * consistente com o banco em funcionamento (nao precisa parar o servidor).
 *
 * Este backup fica no mesmo volume do banco: protege contra erro de dados/deploy, mas NAO
 * contra perda do disco. Copie os .zip para fora do servidor (veja DEPLOY.md).
 */
@Service
@ConditionalOnProperty(name = "ifocus.backup.enabled", havingValue = "true")
public class DatabaseBackupService {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseBackupService.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final String PREFIX = "ifocus-";
    private static final String SUFFIX = ".zip";
    /** Nunca apaga os N backups mais recentes, mesmo que estejam alem da retencao. */
    private static final int MIN_KEEP = 3;

    private final DataSource dataSource;
    private final Path backupDir;
    private final int retentionDays;

    public DatabaseBackupService(
            DataSource dataSource,
            @Value("${ifocus.backup.dir}") String backupDir,
            @Value("${ifocus.backup.retention-days:14}") int retentionDays) {
        this.dataSource = dataSource;
        this.backupDir = Path.of(backupDir).toAbsolutePath();
        this.retentionDays = retentionDays;
    }

    @Scheduled(
            cron = "${ifocus.backup.cron:0 30 3 * * *}",
            zone = "${ifocus.backup.zone:America/Sao_Paulo}")
    public void agendado() {
        try {
            Path arquivo = executar();
            logger.info("Backup do banco criado: {} ({} bytes)", arquivo, Files.size(arquivo));
            limparAntigos();
        } catch (IOException | SQLException exception) {
            // Falha de backup nao deve derrubar a aplicacao; fica registrada no log.
            logger.error("Falha ao criar backup do banco de dados.", exception);
        }
    }

    /** Cria um backup agora e devolve o caminho do .zip. */
    public Path executar() throws IOException, SQLException {
        Files.createDirectories(backupDir);
        Path destino = backupDir.resolve(PREFIX + LocalDateTime.now().format(STAMP) + SUFFIX);
        // O caminho vem da configuracao (nao de entrada de usuario); aspas simples sao escapadas.
        String caminhoSql = destino.toString().replace("\\", "/").replace("'", "''");
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute("BACKUP TO '" + caminhoSql + "'");
        }
        return destino;
    }

    private void limparAntigos() throws IOException {
        if (retentionDays <= 0) {
            return;
        }
        Instant limite = Instant.now().minus(Duration.ofDays(retentionDays));
        List<Path> backups;
        try (Stream<Path> arquivos = Files.list(backupDir)) {
            backups = arquivos
                    .filter(path -> {
                        String nome = path.getFileName().toString();
                        return nome.startsWith(PREFIX) && nome.endsWith(SUFFIX);
                    })
                    .sorted(Comparator.comparing(this::modificadoEm).reversed())
                    .toList();
        }
        for (int i = MIN_KEEP; i < backups.size(); i++) {
            Path antigo = backups.get(i);
            if (modificadoEm(antigo).isBefore(limite)) {
                Files.deleteIfExists(antigo);
                logger.info("Backup antigo removido: {}", antigo.getFileName());
            }
        }
    }

    private Instant modificadoEm(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (IOException exception) {
            return Instant.EPOCH;
        }
    }
}
