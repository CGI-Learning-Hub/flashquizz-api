 package fr.cgi.learninghub.flashquizz.resolver;

 import fr.cgi.learninghub.flashquizz.constant.Tenant;
 import jakarta.json.Json;
 import jakarta.json.JsonObject;
 import org.jboss.logging.Logger;

 import io.quarkus.oidc.TenantResolver;
 import io.vertx.ext.web.RoutingContext;
 import jakarta.enterprise.context.ApplicationScoped;
 import jakarta.enterprise.context.control.ActivateRequestContext;

 import java.io.StringReader;
 import java.util.Base64;

 @ApplicationScoped
 public class OIDCTenantResolver implements TenantResolver {


     private static final Logger log = Logger.getLogger(OIDCTenantResolver.class);

     @Override
     @ActivateRequestContext
     public String resolve(RoutingContext context) {
         String authHeader = context.request().getHeader(Tenant.AUTHORIZATION_HEADER);
         log.debug("Calling endpoint: " + context.request().path());

         // "public" API will go in this condition since it has no Authorization header or other headers useful for tenant resolver
         if (authHeader == null || !authHeader.startsWith(Tenant.BEARER_PREFIX)) {
             return null;
         }

         String token = authHeader.substring(Tenant.BEARER_PREFIX.length());
         String tenantId = extractTenantId(token);

         if (tenantId == null) {
             log.warn(String.format("[Flashquizz@%s::resolve] Tenant ID could not be resolved from the token.", this.getClass().getSimpleName()));
             return null;
         }

         context.put(Tenant.TENANTID, tenantId);
         return tenantId;
     }

     private String extractTenantId(String token) {
         String[] tokenParts = token.split("\\.");
         if (tokenParts.length < 2) {
             log.warn(String.format("[Flashquizz@%s::extractTenantId] Invalid JWT format: missing payload part.", this.getClass().getSimpleName()));
             return null;
         }

         String payload = tokenParts[1];
         String decodedPayload;
         try {
             decodedPayload = new String(Base64.getUrlDecoder().decode(payload));
         } catch (IllegalArgumentException e) {
             log.error(String.format("[Flashquizz@%s::extractTenantId] Invalid JWT format: missing payload part : %s", this.getClass().getSimpleName(), e.getMessage()));

             return null;
         }

         JsonObject jsonPayload;
         try (StringReader reader = new StringReader(decodedPayload)) {
             jsonPayload = Json.createReader(reader).readObject();
         } catch (Exception e) {
             log.error(String.format("[Flashquizz@%s::extractTenantId] Error parsing JWT payload as JSON. : %s", this.getClass().getSimpleName(), e.getMessage()));
             return null;
         }

         String issuer = jsonPayload.getString(Tenant.ISSUER_CLAIM, null);
         if (issuer == null) {
             log.warn(String.format("[Flashquizz@%s::extractTenantId] Issuer (iss) claim not found in JWT.", this.getClass().getSimpleName()));
             return null;
         }

         String[] issuerParts = issuer.split("/");
         if (issuerParts.length == 0) {
             log.warn(String.format("[Flashquizz@%s::extractTenantId] Invalid issuer format in JWT: %s", this.getClass().getSimpleName(), issuer));
             return null;
         }

         return issuerParts[issuerParts.length - 1];
     }
 }

