package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.model.GameApiResponse;
import fr.cgi.learninghub.flashquizz.model.UpdateGameRequest;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Date;

@Path("/quizz/{quizzId}/game")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Game", description = "This API is used to manage games")
@OpenAPIDefinition(
        info = @Info(
                title = "Game API",
                version = "1.0.0",
                description = "This API is used to manage games"
        )
)
@RequestScoped
public class GameResource {

    @POST
    @Operation(description = "Create a new game for a specific quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> createGame(@PathParam("quizzId") Long quizzId) {
        System.out.println("Creating a new game for quiz ID " + quizzId);

        return Uni.createFrom().item(Response.noContent().build());
    }

    @GET
    @Path("/{gameId}")
    @Operation(description = "Retrieve a specific game by ID for a quiz")
    @APIResponse(responseCode = "200", description = "Game retrieved successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GameApiResponse.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<GameApiResponse> getGameById(@PathParam("quizzId") Long quizzId,
                                            @PathParam("gameId") Long gameId) {
        GameApiResponse mockGame = new GameApiResponse();

        mockGame.setId(gameId);
        mockGame.setCreatedDate(new Date());
        mockGame.setCode("123456");
        mockGame.setStarted(new Date());
        mockGame.setFinished(new Date());
        mockGame.setQuestionOrder(2L);

        return Uni.createFrom().item(mockGame);
    }

    @PUT
    @Path("/{gameId}")
    @Operation(description = "Update a specific game by ID for a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> updateGame(@PathParam("quizzId") Long quizzId,
                                    @PathParam("gameId") Long gameId,
                                    @Valid UpdateGameRequest updateGameRequest) {

        return Uni.createFrom().item(Response.noContent().build());
    }

    @DELETE
    @Path("/{gameId}")
    @Operation(description = "Delete a specific game by ID for a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteGame(@PathParam("quizzId") Long quizzId,
                                    @PathParam("gameId") Long gameId) {
        System.out.println("Deleting game ID " + gameId + " for quiz ID " + quizzId);

        return Uni.createFrom().item(Response.noContent().build());
    }
}
