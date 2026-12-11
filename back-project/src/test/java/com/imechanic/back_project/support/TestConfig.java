package com.imechanic.back_project.support;

import org.springframework.boot.flyway.autoconfigure.FlywayMigrationStrategy;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestConfig {

    /** @Primary: reemplaza a SmtpEmailService. */
    @Bean
    @Primary
    public RecordingEmailService recordingEmailService() {
        return new RecordingEmailService();
    }

    /** @Primary: reemplaza al reloj del sistema. */
    @Bean
    @Primary
    public MutableClock mutableClock() {
        return new MutableClock();
    }

    /** Cada contexto de tests empieza con la base vacía y el esquema recién migrado. */
    @Bean
    public FlywayMigrationStrategy cleanMigrateStrategy() {
        return flyway -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
