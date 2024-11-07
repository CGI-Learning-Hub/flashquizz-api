package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.model.CreateGameQuestionBody;
import fr.cgi.learninghub.flashquizz.model.CreateGameResponseBody;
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

@Path("/quizz/{quizzId}/game/{gameId}/questions/{questionId}")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "GameQuestion", description = "This API is used to manage the questions within a game session")
@OpenAPIDefinition(
        info = @Info(
                title = "GameQuestion API",
                version = "1.0.0",
                description = "This API is used to manage questions within a game session"
        )
)
@RequestScoped
public class GameQuestionResource {

    @POST
    @Operation(description = "Create a game question")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> createGameQuestion(@PathParam("quizzId") Long quizzId,
                                            @PathParam("gameId") Long gameId,
                                            @PathParam("questionId") Long questionId,
                                            @Valid CreateGameQuestionBody gameQuestionBody) {

        return Uni.createFrom().item(Response.noContent().build());
    }
}
