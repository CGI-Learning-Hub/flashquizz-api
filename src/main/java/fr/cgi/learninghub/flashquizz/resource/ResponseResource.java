package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.model.CreateResponseBody;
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
@RequestScoped
public class ResponseResource {


    @POST
    @Operation(description = "Create a response for a specific question in a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> createResponse(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @Valid CreateResponseBody newResponse) {

        return Uni.createFrom().item(Response.noContent().build());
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
