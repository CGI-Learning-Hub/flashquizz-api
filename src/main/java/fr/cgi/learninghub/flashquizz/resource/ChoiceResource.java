package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.constant.Token;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import fr.cgi.learninghub.flashquizz.service.ChoiceService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Optional;


@Path("/quizz/{quizzId}/questions/{questionId}/choice")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Choice", description = "This API is used to manage question choices")
@OpenAPIDefinition(
        info = @Info(
                title = "Choice API",
                version = "1.0.0",
                description = "This API is used to manage question choices"
        )
)
@Transactional
@Authenticated
@RequestScoped
public class ChoiceResource {

    @Inject
    JsonWebToken jwt;

    @Inject
    ChoiceService choiceService;


    @POST
    @Operation(description = "Create a choice for a specific question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> createChoice(@PathParam("quizzId") Long quizzId,
                                      @PathParam("questionId") Long questionId,
                                      @Valid CreateChoiceRequest newChoice) {
        Optional<String> userId = jwt.claim(Token.CLAIM_SUB);

        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }

        return choiceService.createChoice(newChoice, quizzId, questionId)
                .replaceWith(Response.noContent().build());
    }


    @PUT
    @Path("/{choiceId}")
    @Operation(description = "Update a specific choice by ID for a question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> updateChoice(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @PathParam("choiceId") Long choiceId,
                                        @Valid CreateChoiceRequest updatedChoice) {
        return Uni.createFrom().item(Response.noContent().build());
    }

    @DELETE
    @Path("/{choiceId}")
    @Operation(description = "Delete a specific choice by ID for a question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteChoice(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @PathParam("choiceId") Long choiceId) {
        return Uni.createFrom().item(Response.noContent().build());
    }

}
