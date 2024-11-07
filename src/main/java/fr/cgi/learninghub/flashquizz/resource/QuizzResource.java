package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import fr.cgi.learninghub.flashquizz.model.CreateQuizzBody;
import fr.cgi.learninghub.flashquizz.model.ResponseQuizz;
import fr.cgi.learninghub.flashquizz.service.QuizzService;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;

import java.net.ResponseCache;
import java.util.Collections;
import java.util.Date;
import java.util.List;


@Path("/quizz")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Quizz", description = "This API is used to manage quizz")
@OpenAPIDefinition(
        info = @Info(
                title = "Quizz API",
                version = "1.0.0",
                description = "This API is used to manage quizz"
        )
)
@RequestScoped
public class QuizzResource {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzService quizzService;


    @GET
    @Operation(description = "Retrieve my quizz")
    @APIResponse(responseCode = "204",
            description = "Quizz created successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ResponseQuizz.class,type = SchemaType.ARRAY)))
    @APIResponse(responseCode = "400",
            description = "Bad Request")
    @APIResponse(responseCode = "401",
            description = "Unauthorized")
    @APIResponse(responseCode = "500",
            description = "Internal Server Error")
    public Uni<List<ResponseQuizz>> list() {
        ResponseQuizz mockQuizz = new ResponseQuizz();
        mockQuizz.setId(10L);
        mockQuizz.setTitle("Mon quizz");
        mockQuizz.setImage("https://monquizz.png");
        mockQuizz.setPublic(true);
        mockQuizz.setDisplayRanking(DisplayRanking.NEVER);
        mockQuizz.setNbOfWinnersDisplayed(NbOfWinnersDisplayed.THREE);
        mockQuizz.setCreationDate(new Date());
        mockQuizz.setModificationDate(new Date());
        mockQuizz.setAuthorId("2fc19a19-9bcc-44f8-aa5c-0e3d38821a5f");

        List<ResponseQuizz> mockList = Collections.singletonList(mockQuizz);
        return Uni.createFrom().item(mockList);
    }

    @GET
    @Path("/{id}")
    @Operation(description = "Retrieve one quizz by ID")
    @APIResponse(responseCode = "200",
            description = "Successful operation",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ResponseQuizz.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<ResponseQuizz> getQuizzById(@PathParam("id") Long id) {
        ResponseQuizz mockQuizz = new ResponseQuizz();
        mockQuizz.setId(id);
        mockQuizz.setTitle("Mon quizz");
        mockQuizz.setImage("https://monquizz.png");
        mockQuizz.setPublic(true);
        mockQuizz.setDisplayRanking(DisplayRanking.NEVER);
        mockQuizz.setNbOfWinnersDisplayed(NbOfWinnersDisplayed.THREE);
        mockQuizz.setCreationDate(new Date());
        mockQuizz.setModificationDate(new Date());
        mockQuizz.setAuthorId("2fc19a19-9bcc-44f8-aa5c-0e3d38821a5f");

        return Uni.createFrom().item(mockQuizz);
    }


    @POST
    @WithTransaction
    @Operation(summary = "Create a quizz", description = "Create a quizz")
    @APIResponse(responseCode = "204",
            description = "Quizz created successfully")
    @APIResponse(responseCode = "400",
            description = "Bad Request")
    @APIResponse(responseCode = "401",
            description = "Unauthorized")
    @APIResponse(responseCode = "500",
            description = "Internal Server Error")
    public Uni<Void> create(@Valid CreateQuizzBody createQuizzBody) {
        return quizzService.createQuizz(createQuizzBody);
    }


    @POST
    @Path("/{quizzId}/duplicate")
    @Operation(description = "Duplicate a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> duplicateQuizz(@PathParam("quizzId") Long quizzId) {

        return Uni.createFrom().item(Response.noContent().build());
    }

    @PUT
    @Path("/{id}")
    @Operation(description = "Update a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> updateQuizz(@PathParam("id") Long id, @Valid ResponseQuizz updatedQuizz) {
        return Uni.createFrom().item(Response.noContent().build());
    }


    @DELETE
    @Path("/{id}")
    @Operation(description = "Delete a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteQuizz(@PathParam("id") Long id) {
        return Uni.createFrom().item(Response.noContent().build());
    }
}
