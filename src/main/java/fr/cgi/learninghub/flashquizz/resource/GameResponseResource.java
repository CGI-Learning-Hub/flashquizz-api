package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.model.CreateGameResponseRequest;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/quizz/{quizzId}/game/{gameId}/questions/{questionId}/responses")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "GameResponse", description = "This API is used to manage the responses within a game session")
@OpenAPIDefinition(
        info = @Info(
                title = "GameResponse API",
                version = "1.0.0",
                description = "This API is used to manage responses within a game session"
        )
)
@RequestScoped
public class GameResponseResource {

    @POST
    @Operation(description = "Create a response for a question in a game")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> createGameResponse(@PathParam("quizzId") Long quizzId,
                                            @PathParam("gameId") Long gameId,
                                            @PathParam("questionId") Long questionId,
                                            @Valid CreateGameResponseRequest gameResponse) {

        return Uni.createFrom().item(Response.noContent().build());
    }
}
