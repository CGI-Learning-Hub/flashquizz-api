package fr.cgi.learninghub.flashquizz.resolver;

import fr.cgi.learninghub.flashquizz.constant.Tenant;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.ContextNotActiveException;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@PersistenceUnitExtension
@ApplicationScoped
public class HibernateSchemaTenantResolver implements TenantResolver {

    @Inject
    RoutingContext context;

    @Inject
    WebSocketConnection connection;

    private final Map<String, String> mapping = new HashMap<>();

    private static final Logger log = Logger.getLogger(HibernateSchemaTenantResolver.class);

    public HibernateSchemaTenantResolver(
            @ConfigProperty(name = "flashquizz.tenant.mapping") Optional<String> rawMapping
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
        log.infof("[TenantMapping] %s", mapping);
    } 

    @Override
    public String getDefaultTenantId() {
        return Tenant.TENANT_DEFAULT;
    }

    @Override
    public String resolveTenantId() {
        String origin = null;

        // 1. Essayer de récupérer l'origine via WebSocket (si contexte actif)
        try {
            if (connection != null && connection.handshakeRequest() != null) {
                origin = connection.handshakeRequest().header("Origin");
            }
        } catch (ContextNotActiveException e) {
            log.warn("[resolveTenantId] WebSocket context not active, falling back to HTTP context");
        }

        // 2. Si échec, essayer via le RoutingContext HTTP
        if (origin == null && context != null) {
            origin = context.request().authority().toString();
            log.info("[resolveTenantId] origin : " + origin);
        }

        // 3. Si toujours pas trouvé, fallback
        if (origin == null) {
            log.warn("Origin not found, returning default tenant ID");
            return getDefaultTenantId();
        }

        // 4. Résolution à partir de l'origin
        String tenant = resolveFromHost(origin);
        if (tenant == null) {
            log.warn("Tenant resolution failed, returning default tenant ID");
            return getDefaultTenantId();
        }

        return tenant;
    }

    private String resolveFromHost(String origin) {
        log.infof("[TenantMapping::resolveFromHost] %s", mapping);
        String key = origin.replace("http://", "").replace("https://", "");
        return mapping.getOrDefault(key, null);
    }
}
