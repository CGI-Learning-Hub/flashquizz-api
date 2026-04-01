package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.entities.TemplateQuizz;
import fr.cgi.learninghub.flashquizz.model.quizz.QuizzApiResponse;
import fr.cgi.learninghub.flashquizz.service.TemplateQuizzService;
import io.quarkus.security.Authenticated;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/quizz/templates")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "TemplateQuizz", description = "This API is used to manage quizz templates")
@Transactional
@Authenticated
@RequestScoped
public class TemplateQuizzResource {

    @Inject
    TemplateQuizzService templateQuizzService;

    @GET
    @Operation(description = "Retrieve all quizz templates")
    @APIResponse(responseCode = "200",
            description = "Templates found successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = TemplateQuizz.class, type = SchemaType.ARRAY)))
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> getAllTemplates() {
        return Uni.createFrom().item(templateQuizzService.getAllTemplates())
                .map(templates -> Response.ok(templates).build());
    }

    @POST
    @Path("/{templateId}/duplicate")
    @Operation(description = "Duplicate a template as a new quizz")
    @APIResponse(responseCode = "200",
            description = "Quizz created successfully",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = QuizzApiResponse.class)))
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Template not found")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> duplicateTemplate(@PathParam("templateId") Long templateId) {
        return templateQuizzService.duplicateTemplate(templateId)
                .map(quizz -> Response.ok(quizz).build());
    }
}