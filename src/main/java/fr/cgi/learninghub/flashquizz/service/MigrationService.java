package fr.cgi.learninghub.flashquizz.service;

import io.quarkus.runtime.StartupEvent;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.flywaydb.core.Flyway;
import org.jboss.logging.Logger;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
@RegisterForReflection
public class MigrationService {

    private static final Logger log = Logger.getLogger(MigrationService.class);

    @Inject
    Flyway flyway;
    @ConfigProperty(name = "quarkus.datasource.jdbc.url")
    String datasourceUrl;

    @ConfigProperty(name = "quarkus.datasource.username")
    String datasourceUsername;

    @ConfigProperty(name = "quarkus.datasource.password")
    String datasourcePassword;
    @ConfigProperty(name = "quarkus.flyway.schemas")
    List<String> schemas;

    void onStart(@Observes StartupEvent ev) {
        migrateSchemas();
    }

    public void migrateSchemas() {
        log.info("Migration started");
        log.info("Using datasourceUrl: " + datasourceUrl);
        log.info("Using datasourceUsername: " + datasourceUsername);
        log.debug("Using datasourcePassword: " + datasourcePassword);
        log.info("schema: " + Arrays.toString(flyway.getConfiguration().getSchemas()));
        schemas.forEach(schema -> {
           log.info("Proceeding migration for schema: " + schema);
           Flyway.configure()
                   .dataSource(flyway.getConfiguration().getDataSource())
                   .schemas(schema)
                   .resourceProvider(flyway.getConfiguration().getResourceProvider())
                   .javaMigrationClassProvider(flyway.getConfiguration().getJavaMigrationClassProvider())
                   .load()
                   .migrate();
        });
        log.info("Migration ended");
    }
}