package com.sms.config;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;

import javax.sql.DataSource;

/**
 * Configures and runs Flyway migrations on startup.
 * Dev profile adds classpath:db/dev-migration (sample students V3); prod forbids clean and validates strictly.
 */
public final class FlywayConfig {

    private FlywayConfig() {
    }

    public static Flyway migrate(DataSource dataSource, boolean prodProfile) {
        FluentConfiguration config = Flyway.configure()
                .dataSource(dataSource)
                .cleanDisabled(true)
                .validateOnMigrate(prodProfile);

        if (prodProfile) {
            config.locations("classpath:db/migration");
        } else {
            config.locations("classpath:db/migration", "classpath:db/dev-migration");
        }

        Flyway flyway = config.load();
        flyway.migrate();
        return flyway;
    }
}
