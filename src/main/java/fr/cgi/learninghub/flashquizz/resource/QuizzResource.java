package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.constant.Token;
import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.exception.QuizzNotFoundException;
import fr.cgi.learninghub.flashquizz.model.CreateQuizzBody;
import fr.cgi.learninghub.flashquizz.model.QuizzTrashBody;
import fr.cgi.learninghub.flashquizz.model.ResponseHomeQuizz;
import fr.cgi.learninghub.flashquizz.service.QuizzService;
import io.quarkus.security.Authenticated;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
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
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;


import java.util.Optional;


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
@Transactional
@Authenticated
@RequestScoped
public class QuizzResource {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Inject
    QuizzService quizzService;

    @Inject
    JsonWebToken jwt;

    @Transactional
    @GET
    @Operation(description = "Retrieve my quizz")
    @APIResponse(responseCode = "200",
            description = "Quizz found successfully",
            content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ResponseHomeQuizz.class,type = SchemaType.ARRAY)))
    @APIResponse(responseCode = "400",
            description = "Bad Request")
    @APIResponse(responseCode = "401",
            description = "Unauthorized")
    @APIResponse(responseCode = "500",
            description = "Internal Server Error")
    public Uni<Response> list(@QueryParam(Field.DELETED) Boolean deleted, @QueryParam(Field.SEARCH) String search, @QueryParam(Field.PAGE) @DefaultValue("0") int page, @QueryParam(Field.LIMIT) @DefaultValue("12") int limit) {
        String userId = jwt.getClaim(Field.SUB);
        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }
        return quizzService.getAllQuizz(deleted, search, page, limit, userId)
            .map(quizzes -> Response.ok(quizzes).build());
    }

    @GET
    @Path("/{id}")
    @Operation(description = "Retrieve one quizz by ID")
    @APIResponse(responseCode = "200",
            description = "Successful operation",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ResponseHomeQuizz.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> getQuizzById(@PathParam(Field.ID) Long id) {
        String userId = jwt.getClaim(Field.SUB);
        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }
        return Uni.createFrom().item(() -> id)
                .runSubscriptionOn(Infrastructure.getDefaultExecutor())
                .flatMap(quizzService::getQuizzById)
                .onItem().ifNotNull().transform(quizz -> Response.ok(quizz).build())
                .onItem().ifNull().failWith(new QuizzNotFoundException());
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(summary = "Create a quizz", description = "Create a quizz")
    @APIResponse(responseCode = "204",
            description = "Quizz created successfully")
    @APIResponse(responseCode = "400",
            description = "Bad Request")
    @APIResponse(responseCode = "401",
            description = "Unauthorized")
    @APIResponse(responseCode = "500",
            description = "Internal Server Error")
    public Uni<Response> create(@Valid CreateQuizzBody createQuizzBody) {
        Optional<String> userId = jwt.claim(Token.CLAIM_SUB);

        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }

        return quizzService.createQuizz(createQuizzBody, userId.get())
                .replaceWith(Response.noContent().build());
    }

    @POST
    @Path("/{quizzId}/duplicate")
    @Operation(description = "Duplicate a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> duplicateQuizz(@PathParam(Field.QUIZZ_ID) Long quizzId) {
        return quizzService.duplicateQuizz(quizzId)
                .replaceWith(Response.noContent().build());
    }

    @PUT
    @Path("/{id}")
    @Operation(description = "Update a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Uni<Response> updateQuizz(@PathParam(Field.ID) Long id, @Valid CreateQuizzBody updatedQuizzBody) {
        return quizzService.updateQuizz(id, updatedQuizzBody)
                .replaceWith(Response.noContent().build());
    }

    @PATCH
    @Path("/{id}/trash")
    @Operation(description = "Move a quizz in trash")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> updateQuizzBin(@PathParam(Field.ID) Long id, @Valid QuizzTrashBody updatedQuizzBody) {
        return quizzService.moveQuizzToTrash(id, updatedQuizzBody)
                .replaceWith(Response.noContent().build());
    }

    @DELETE
    @Path("/{id}")
    @Operation(description = "Delete a quizz by ID")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<Response> deleteQuizz(@PathParam(Field.ID) Long id) {
        log.info("Delete " + id);
        return quizzService.deleteQuizz(id)
                .replaceWith(Response.noContent().build());
    }
}
