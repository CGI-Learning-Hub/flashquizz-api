package fr.cgi.learninghub.flashquizz.service;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
public class MigrationService {

    private static final Logger log = Logger.getLogger(MigrationService.class);

    @Inject
    Flyway flyway;

    @ConfigProperty(name = "quarkus.flyway.schemas")
    List<String> schemas;

    void onStart(@Observes StartupEvent ev) {
        migrateSchemas();
    }

    public void migrateSchemas() {
        log.info("Migration started");
        for (String schema : schemas) {
            Flyway.configure()
                .dataSource(flyway.getConfiguration().getDataSource())
                .schemas(schema)
                .load()
                .migrate();
        }
        log.info("Migration ended");
    }
}
