package fr.cgi.learninghub.flashquizz.resolver;

import fr.cgi.learninghub.flashquizz.constant.Tenant;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.ContextNotActiveException;
import jakarta.enterprise.inject.Instance;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import io.quarkus.vertx.http.runtime.CurrentVertxRequest;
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
    CurrentVertxRequest currentVertxRequest;

    @Inject
    Instance<WebSocketConnection> wsConn;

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
            if (wsConn != null && !wsConn.isUnsatisfied()) {
                WebSocketConnection c = wsConn.get();
                if (c != null && c.handshakeRequest() != null) {
                    origin = c.handshakeRequest().header("Origin");
                }
            }
        } catch (ContextNotActiveException e) {
            // log.warn("[resolveTenantId] WebSocket context not active, falling back to HTTP context");
        }

        // 2. Si échec, essayer via le RoutingContext HTTP
        if (origin == null && currentVertxRequest != null) {
            RoutingContext rc = currentVertxRequest.getCurrent(); // null hors requête
            if (rc != null && rc.request() != null && rc.request().authority() != null) {
                origin = rc.request().authority().toString();
            }
        }

        // 3. Si toujours pas trouvé, fallback
        if (origin == null) {
            return getDefaultTenantId();
        }

        // 4. Résolution à partir de l'origin
        String tenant = resolveFromHost(origin);
        if (tenant == null) {
            return getDefaultTenantId();
        }

        return tenant;
    }

    private String resolveFromHost(String origin) {
        String key = origin.replace("http://", "").replace("https://", "");
        return mapping.getOrDefault(key, null);
    }
}
