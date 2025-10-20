package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.model.choice.UpdateChoiceRequest;
import fr.cgi.learninghub.flashquizz.service.ChoiceService;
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

import java.util.List;

@Path("/quizz/{quizzId}/questions/{questionId}/choices")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Choice", description = "This API is used to manage question choices")
@OpenAPIDefinition(info = @Info(title = "Choice API", version = "1.0.0", description = "This API is used to manage question choices"))
@Transactional
@Authenticated
@RequestScoped
public class ChoiceResource {

        @Inject
        ChoiceService choiceService;

        @PUT
        @Operation(description = "Update all choices for a question (replaces existing choices with new order)")
        @APIResponse(responseCode = "204", description = "No Content")
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> updateAllChoices(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId,
                        @Valid List<UpdateChoiceRequest> choices) {
                return choiceService.updateAllChoices(quizzId, questionId, choices)
                                .replaceWith(Response.noContent().build());
        }
}