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
import java.util.concurrent.ConcurrentHashMap;

@PersistenceUnitExtension
@ApplicationScoped
public class HibernateSchemaTenantResolver implements TenantResolver {

    @Inject
    CurrentVertxRequest currentVertxRequest;

    @Inject
    Instance<WebSocketConnection> wsConn;

    private final Map<String, String> mapping = new HashMap<>();

    private final Map<String, String> tenantCache = new ConcurrentHashMap<>();

    private static final ThreadLocal<String> threadLocalTenant = new ThreadLocal<>();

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
        log.info(String.format("[Flashquizz@%s::postConstruct] HibernateSchemaTenantResolver initialized",
                this.getClass().getSimpleName()));
    }

    @Override
    public String getDefaultTenantId() {
        return Tenant.TENANT_DEFAULT;
    }

    @Override
    public String resolveTenantId() {
        // 1. Vérifier le ThreadLocal d'abord (pour les worker threads)
        String threadLocalValue = threadLocalTenant.get();
        if (threadLocalValue != null) {
            log.debug(String.format("[resolveTenantId] Tenant resolved from ThreadLocal: %s", threadLocalValue));
            return threadLocalValue;
        }

        String gameCode = extractGameCode();

        // 2. Vérifier le cache si on a un code de jeu
        if (gameCode != null) {
            String cachedTenant = tenantCache.get(gameCode);
            if (cachedTenant != null) {
                log.debug(String.format("[Flashquizz@HibernateSchemaTenantResolver::resolveTenantId] Tenant resolved from cache for game %s: %s",
                        gameCode, cachedTenant));
                return cachedTenant;
            }
        }

        String origin = null;

        // 3. Essayer de récupérer l'origine via WebSocket (si contexte actif)
        try {
            if (wsConn != null && !wsConn.isUnsatisfied()) {
                WebSocketConnection c = wsConn.get();
                log.debug("Websocket connection established");
                if (c != null && c.handshakeRequest() != null) {
                    origin = c.handshakeRequest().header("Origin");
                }
            }
        } catch (ContextNotActiveException e) {
            log.warn("[resolveTenantId] WebSocket context not active, falling back to HTTP context");
        }

        // 4. Si échec, essayer via le RoutingContext HTTP
        if (origin == null && currentVertxRequest != null) {
            RoutingContext rc = currentVertxRequest.getCurrent();
            if (rc != null && rc.request() != null && rc.request().authority() != null) {
                origin = rc.request().authority().toString();
            }
        }

        // 5. Si toujours pas trouvé, fallback
        if (origin == null) {
            log.debug(String.format("[Flashquizz@HibernateSchemaTenantResolver::resolveTenantId] Origin is null, tenant default used"));;
            return getDefaultTenantId();
        }

        // 6. Résolution à partir de l'origin
        String tenant = resolveFromHost(origin);
        if (tenant == null) {
            return getDefaultTenantId();
        }

        // 7. Mettre en cache si on a un code de jeu
        if (gameCode != null) {
            tenantCache.put(gameCode, tenant);
        }

        return tenant;
    }

    private String resolveFromHost(String origin) {
        String key = origin.replace("http://", "").replace("https://", "");
        return mapping.getOrDefault(key, null);
    }

    private String extractGameCode() {
        try {
            if (wsConn != null && !wsConn.isUnsatisfied()) {
                WebSocketConnection c = wsConn.get();
                if (c != null) {
                    String code = c.pathParam("code");
                    if (code != null) {
                        return code;
                    }
                }
            }
        } catch (ContextNotActiveException e) {
            // Ignorer, on essaiera via HTTP
        }

        if (currentVertxRequest != null) {
            RoutingContext rc = currentVertxRequest.getCurrent();
            if (rc != null) {
                String path = rc.request().path();
                if (path != null && path.contains("/code/")) {
                    String[] parts = path.split("/code/");
                    if (parts.length > 1) {
                        String code = parts[1].split("/")[0];
                        return code;
                    }
                }
                String code = rc.pathParam("code");
                if (code != null) {
                    return code;
                }
            }
        }

        return null;
    }

    public void setThreadLocalTenant(String tenantId) {
        threadLocalTenant.set(tenantId);
        log.debug(String.format("[setThreadLocalTenant] Tenant set to ThreadLocal: %s", tenantId));
    }

    public void clearThreadLocalTenant() {
        threadLocalTenant.remove();
    }

    public void registerTenantForGame(String gameCode, String tenantId) {
        tenantCache.put(gameCode, tenantId);
        log.info(String.format("[registerTenantForGame] Tenant registered for game %s: %s", gameCode, tenantId));
    }

    public String getTenantForGame(String gameCode) {
        return tenantCache.get(gameCode);
    }

    public void invalidateCache(String gameCode) {
        String removed = tenantCache.remove(gameCode);
        if (removed != null) {
            log.info(String.format("[invalidateCache] Cache invalidated for game %s", gameCode));
        }
    }

    public void clearCache() {
        tenantCache.clear();
        log.info("[clearCache] All tenant cache cleared");
    }
}