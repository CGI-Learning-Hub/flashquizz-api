package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.model.game.UpdateGameRequest;
import fr.cgi.learninghub.flashquizz.service.GameService;
import io.quarkus.security.Authenticated;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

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
@Transactional
@Authenticated
@RequestScoped
public class GameResource {

    @Inject
    SecurityHelper securityHelper;
    @Inject
    GameService gameService;

    @POST
    @Operation(description = "Create a new game for a specific quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> createGame(@PathParam("quizzId") Long quizzId) {
        return gameService.createGame(quizzId, securityHelper.getCurrentUserId())
                .map(game -> Response.status(Response.Status.CREATED).entity(game).build());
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
        return gameService.updateGame(quizzId, gameId, updateGameRequest)
                .replaceWith(Response.noContent().build());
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
        return gameService.deleteGame(quizzId, gameId)
                .replaceWith(Response.noContent().build());
    }
}
