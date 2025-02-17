package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.model.CreateGameUserRequest;
import fr.cgi.learninghub.flashquizz.model.GameUserApiResponse;
import fr.cgi.learninghub.flashquizz.model.UpdateGameUserRequest;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Collections;
import java.util.List;

@Path("/quizz/{quizzId}/game/{gameId}/users")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "GameUser", description = "This API is used to manage users within games")
@OpenAPIDefinition(
        info = @Info(
                title = "GameUser API",
                version = "1.0.0",
                description = "This API is used to manage users within games"
        )
)
@RequestScoped
public class GameUserResource {

    @GET
    @Operation(description = "Retrieve all users for a specific game")
    @APIResponse(responseCode = "200", description = "Game users retrieved successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = GameUserApiResponse.class, type = SchemaType.ARRAY)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<List<GameUserApiResponse>> getGameUsers(@PathParam("quizzId") Long quizzId,
                                                       @PathParam("gameId") Long gameId) {
        GameUserApiResponse mockUser = new GameUserApiResponse();

        mockUser.setId(1L);
        mockUser.setUsername("Mathias");
        mockUser.setColor("#2D2D2D");
        mockUser.setPoints(10L);
        mockUser.setUserId("2fc19a19-9bcc-44f8-aa5c-0e3d38821a5f");

        List<GameUserApiResponse> mockUsers = Collections.singletonList(mockUser);

        return Uni.createFrom().item(mockUsers);
    }

    @POST
    @Operation(description = "Create a new user for a specific game")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> createGameUser(@PathParam("quizzId") Long quizzId,
                                        @PathParam("gameId") Long gameId,
                                        @Valid CreateGameUserRequest createGameUserRequest) {
        System.out.println("Creating user in game ID " + gameId + " for quiz ID " + quizzId);
        System.out.println("Username: " + createGameUserRequest.getUsername());
        System.out.println("Color: " + createGameUserRequest.getColor());

        return Uni.createFrom().item(Response.noContent().build());
    }

    @PUT
    @Path("/{userId}")
    @Operation(description = "Update a specific user in a game")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> updateGameUser(@PathParam("quizzId") Long quizzId,
                                        @PathParam("gameId") Long gameId,
                                        @PathParam("userId") Long userId,
                                        @Valid UpdateGameUserRequest updateGameUserRequest) {
        System.out.println("Updating user ID " + userId + " in game ID " + gameId + " for quiz ID " + quizzId);
        System.out.println("New Username: " + updateGameUserRequest.getUsername());
        System.out.println("New Color: " + updateGameUserRequest.getColor());
        System.out.println("New Points: " + updateGameUserRequest.getPoints());

        return Uni.createFrom().item(Response.noContent().build());
    }

    @DELETE
    @Path("/{userId}")
    @Operation(description = "Delete a specific user from a game")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteGameUser(@PathParam("quizzId") Long quizzId,
                                        @PathParam("gameId") Long gameId,
                                        @PathParam("userId") Long userId) {
        System.out.println("Deleting user ID " + userId + " from game ID " + gameId + " for quiz ID " + quizzId);

        return Uni.createFrom().item(Response.noContent().build());
    }
}
