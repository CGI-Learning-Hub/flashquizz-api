package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.constant.Token;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import fr.cgi.learninghub.flashquizz.service.QuestionResponseService;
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


@Path("/quizz/{quizzId}/questions/{questionId}/responses")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Response", description = "This API is used to manage responses")
@OpenAPIDefinition(
        info = @Info(
                title = "Response API",
                version = "1.0.0",
                description = "This API is used to manage responses"
        )
)
@Transactional
@Authenticated
@RequestScoped
public class QuestionResponseResource {

    @Inject
    JsonWebToken jwt;

    @Inject
    QuestionResponseService questionResponseService;


    @POST
    @Operation(description = "Create a response for a specific question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> createResponse(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @Valid CreateResponseBody newResponse) {
        Optional<String> userId = jwt.claim(Token.CLAIM_SUB);

        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }

        return questionResponseService.createResponse(newResponse, quizzId, questionId)
                .replaceWith(Response.noContent().build());
    }


    @PUT
    @Path("/{responseId}")
    @Operation(description = "Update a specific response by ID for a question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> updateResponse(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @PathParam("responseId") Long responseId,
                                        @Valid CreateResponseBody updatedResponse) {
        return Uni.createFrom().item(Response.noContent().build());
    }

    @DELETE
    @Path("/{responseId}")
    @Operation(description = "Delete a specific response by ID for a question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteResponse(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @PathParam("responseId") Long responseId) {
        return Uni.createFrom().item(Response.noContent().build());
    }

}
