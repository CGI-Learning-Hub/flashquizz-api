package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.constant.AppConfig;
import fr.cgi.learninghub.flashquizz.service.LogoutService;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Path("/sso")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "SSO", description = "This API is used to manage SSO proxy")
@OpenAPIDefinition(
        info = @Info(
                title = "SSO API",
                version = "1.0.0",
                description = "This API is used to handle SSO proxy"
        )
)
@RequestScoped
public class SsoResource {

    private final Logger log = Logger.getLogger(SsoResource.class);

    private final AppConfig appConfig;
    private final LogoutService logoutService;

    @Inject
    public SsoResource(AppConfig appConfig, LogoutService logoutService) {
        this.appConfig = appConfig;
        this.logoutService = logoutService;
    }


    @POST
    @Path("/back-channel/logout")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Operation(
            summary = "proxy api with services to trigger their federated logout back-channel",
            description = "proxy api with services to trigger their federated logout back-channel")
    public Uni<Void> backChannelEntLogout(@FormParam("logout_token") String logoutToken) {
        return logoutService.triggerBackChannel(logoutToken)
                .onFailure()
                .invoke(err -> log.errorf("Back-channel logout failed: %s", err.getMessage()));
    }
}
