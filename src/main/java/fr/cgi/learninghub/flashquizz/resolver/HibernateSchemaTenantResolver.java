package fr.cgi.learninghub.flashquizz.resolver;

import fr.cgi.learninghub.flashquizz.constant.Tenant;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.enterprise.inject.Default;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Default
@PersistenceUnitExtension
@RequestScoped
public class HibernateSchemaTenantResolver implements TenantResolver {

    @Inject
    RoutingContext context;

    private final Map<String, String> mapping = new HashMap<>();

    private static final Logger log = Logger.getLogger(HibernateSchemaTenantResolver.class);

    public HibernateSchemaTenantResolver(
            @ConfigProperty(name = "quarkus.hibernate.tenant.mapping") Optional<String> rawMapping
    ) {
        rawMapping.ifPresent(mappingStr -> {
            for (String entry : mappingStr.split(",")) {
                String[] parts = entry.split("=");
                if (parts.length == 2) {
                    mapping.put(parts[0].trim(), parts[1].trim());
                }
            }
        });
    }

    @PostConstruct
    public void postConstruct() {
        log.info(String.format("[Flashquizz@%s::postConstruct] HibernateSchemaTenantResolver initialized", this.getClass().getSimpleName()));
    } 

    @Override
    public String getDefaultTenantId() {
        return Tenant.TENANT_DEFAULT;
    }

    @ActivateRequestContext
    @Override
    public String resolveTenantId() {
        String origin = context.request().getHeader(Tenant.TENANT_ORIGIN);
        String tenant = resolveFromHost(origin != null ? origin : "");
        if (tenant == null) {
            log.warn(String.format("[Flashquizz@%s::resolveTenantId] Tenant ID not found, returning default", this.getClass().getSimpleName()));
            return getDefaultTenantId();
        }
        return tenant;
    }

    private String resolveFromHost(String origin) {
        String key = origin.replace("http://", "").replace("https://", "");
        return mapping.getOrDefault(key, null);
    }
}
