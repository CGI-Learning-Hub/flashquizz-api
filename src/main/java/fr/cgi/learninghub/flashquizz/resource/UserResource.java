package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.model.UserApiResponse;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

@Path("/user")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "User", description = "This API is used to manage users")
@OpenAPIDefinition(
        info = @Info(
                title = "User API",
                version = "1.0.0",
                description = "This API is used to manage users"
        )
)
@RequestScoped
public class UserResource {
    private static final Logger log = Logger.getLogger(QuizzResource.class);


    @GET
    @Path("/users/{userId}")
    @Operation(description = "Retrieve a user by ID")
    @APIResponse(responseCode = "200",
            description = "Successful operation",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = UserApiResponse.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<UserApiResponse> getUserById(@PathParam("userId") Long userId) {
        UserApiResponse mockUser = new UserApiResponse();
        mockUser.setId(userId);
        mockUser.setUsername("Mathieu");
        mockUser.setImage("https://monquizz.png");
        mockUser.setEmail("mathieu.dacosta@gmail.com");

        return Uni.createFrom().item(mockUser);
    }
}
