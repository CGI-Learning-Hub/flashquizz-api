package fr.cgi.learninghub.flashquizz.resolver;

import fr.cgi.learninghub.flashquizz.constant.Tenant;
import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import io.vertx.ext.web.RoutingContext;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import jakarta.enterprise.inject.Default;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

@Default
@PersistenceUnitExtension
@RequestScoped
public class HibernateSchemaTenantResolver implements TenantResolver {

    @Inject
    RoutingContext context;

    private static final Logger log = Logger.getLogger(HibernateSchemaTenantResolver.class);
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
        String tenantId = context.get(Tenant.TENANTID);
        if (tenantId == null) {
            log.warn(String.format("[Flashquizz@%s::resolveTenantId] Tenant ID not found, returning default", this.getClass().getSimpleName()));
            return getDefaultTenantId();
        }
        return tenantId;
    }
}
