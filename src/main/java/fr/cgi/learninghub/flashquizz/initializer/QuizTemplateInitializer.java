package fr.cgi.learninghub.flashquizz.initializer;

import fr.cgi.learninghub.flashquizz.resolver.HibernateSchemaTenantResolver;
import io.quarkus.runtime.StartupEvent;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import fr.cgi.learninghub.flashquizz.initializer.TemplateQuizzInitializerService;

import java.util.Optional;

@ApplicationScoped
public class QuizTemplateInitializer {

    @Inject @PersistenceUnitExtension HibernateSchemaTenantResolver tenantResolver;
    @Inject TemplateQuizzInitializerService initializerService;

    @ConfigProperty(name = "flashquizz.tenant.mapping")
    Optional<String> rawMapping;

    void onStart(@Observes StartupEvent event) {
        if (rawMapping.isEmpty()) return;

        for (String entry : rawMapping.get().split(",")) {
            String[] parts = entry.split("=");
            if (parts.length != 2) continue;
            String tenantId = parts[1].trim();
            try {
                tenantResolver.setThreadLocalTenant(tenantId);
                initializerService.insertTemplatesIfNeeded();
            } finally {
                tenantResolver.clearThreadLocalTenant();
            }
        }
    }
}