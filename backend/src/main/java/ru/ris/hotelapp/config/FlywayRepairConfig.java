package ru.ris.hotelapp.config;

import org.flywaydb.core.Flyway;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Если уже применённые миграции позже правили в репозитории, Flyway падает с checksum mismatch.
 * {@link Flyway#repair()} обновляет контрольные суммы в {@code flyway_schema_history} без повторного
 * выполнения SQL (актуально для Docker / dev после смены цен в V2/V3).
 */
@Configuration
@Profile("docker")
public class FlywayRepairConfig {

    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            flyway.repair();
            flyway.migrate();
        };
    }
}
