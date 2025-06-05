package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.model.game.GameApiResponse;
import fr.cgi.learninghub.flashquizz.service.GameService;
import io.quarkus.security.Authenticated;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/game/public")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "GamePublic", description = "This API is used to manage games public")
@OpenAPIDefinition(
        info = @Info(
                title = "Game API",
                version = "1.0.0",
                description = "This API is used to manage games public"
        )
)
@Transactional
@RequestScoped
public class GamePublic {

    @Inject
    GameService gameService;

    @GET
    @Path("/quizz/{quizzId}")
    @Operation(description = "Retrieve a all games for a quiz")
    @APIResponse(responseCode = "200", description = "Games retrieved successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GameApiResponse.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> getGames(@PathParam("quizzId") Long quizzId) {
        return gameService.getGamesByQuizzId(quizzId)
                .map(quizzes -> Response.ok(quizzes).build());
    }

    @GET
    @Path("/code/{code}")
    @Operation(description = "Retrieve a all games for a quiz")
    @APIResponse(responseCode = "200", description = "Games retrieved successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GameApiResponse.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> getGames(@PathParam("code") String code) {
        return gameService.getGameByCode(code)
                .map(game -> Response.ok(new GameApiResponse(game)).build());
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
    public Uni<Response> getGameById(@PathParam("gameId") Long gameId) {
        return gameService.getGameById(gameId)
                .map(game -> Response.ok(new GameApiResponse(game)).build());
    }
}
