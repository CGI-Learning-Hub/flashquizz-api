package fr.cgi.learninghub.flashquizz.resource;

import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.QuestionApiResponse;
import fr.cgi.learninghub.flashquizz.service.QuestionService;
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
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Collections;

@Path("/quizz/{quizzId}/questions")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Question", description = "This API is used to manage questions")
@OpenAPIDefinition(info = @Info(title = "Question API", version = "1.0.0", description = "This API is used to manage questions"))
@Transactional
@Authenticated
@RequestScoped
public class QuestionResource {

        @Inject
        QuestionService questionService;

        @GET
        @Operation(description = "Retrieve all questions for a specific quiz")
        @APIResponse(responseCode = "200", description = "Successful operation", content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuestionApiResponse.class, type = SchemaType.ARRAY)))
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> getQuestions(@PathParam("quizzId") Long quizzId) {
                return questionService.getAllQuestion(quizzId)
                                .map(questionList -> Response.ok(questionList.stream()
                                                .map(QuestionApiResponse::new)
                                                .toList()).build());
        }

        @GET
        @Path("/{questionId}")
        @Operation(description = "Retrieve a specific question by ID for a quiz")
        @APIResponse(responseCode = "200", description = "Successful operation", content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuestionApiResponse.class)))
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> getQuestionById(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId) {
                return questionService.getQuestionById(quizzId, questionId)
                                .map(question -> Response.ok(new QuestionApiResponse(question)).build());
        }

        @POST
        @Operation(description = "Create a new question for a specific quiz")
        @APIResponse(responseCode = "204", description = "No Content")
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        @Consumes(MediaType.MULTIPART_FORM_DATA)
        public Uni<Response> createQuestion(@PathParam("quizzId") Long quizzId,
                        @Valid CreateQuestionRequest createQuestionRequest) {
                return questionService.createQuestion(createQuestionRequest, quizzId)
                                .replaceWith(Response.noContent().build());
        }

        @PUT
        @Path("/{questionId}")
        @Operation(description = "Update a specific question by ID for a quiz")
        @APIResponse(responseCode = "204", description = "No Content")
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        @Consumes(MediaType.MULTIPART_FORM_DATA)
        public Uni<Response> updateQuestion(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId,
                        @Valid UpdateQuestionRequest updatedQuestion) {

                return questionService.updateQuestion(quizzId, questionId, updatedQuestion)
                                .replaceWith(Response.noContent().build());
        }

        @DELETE
        @Path("/{questionId}")
        @Operation(description = "Delete a specific question by ID for a quiz")
        @APIResponse(responseCode = "204", description = "No Content")
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> deleteQuestion(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId) {
                return questionService.deleteQuestion(quizzId, questionId)
                                .replaceWith(Response.noContent().build());
        }

        @GET
        @Path("/{questionId}/mediatype")
        @Produces(MediaType.APPLICATION_JSON)
        public Uni<Response> getQuestionMediaType(@PathParam("quizzId") String quizzId,
                        @PathParam("questionId") String questionId) {
                return questionService.getQuestionById(Long.parseLong(quizzId), Long.parseLong(questionId))
                                .map(question -> Response
                                                .ok(Collections.singletonMap("contentType", question.getMediaType()))
                                                .build());

        }

        @PUT
        @Path("/{questionId}/order/{newOrder}")
        @Operation(description = "Order a question")
        @APIResponse(responseCode = "204", description = "No Content")
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> orderQuestion(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId,
                        @PathParam("newOrder") Long newOrder) {
                return questionService.orderQuestion(quizzId, questionId, newOrder)
                                .replaceWith(Response.noContent().build());
        }

        @POST
        @Path("/{questionId}/duplicate")
        @Operation(description = "Duplicate a specific question by ID for a quiz")
        @APIResponse(responseCode = "200", description = "Successful operation", content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuestionApiResponse.class)))
        @APIResponse(responseCode = "400", description = "Bad Request")
        @APIResponse(responseCode = "401", description = "Unauthorized")
        @APIResponse(responseCode = "500", description = "Internal Server Error")
        public Uni<Response> duplicateQuestion(@PathParam("quizzId") Long quizzId,
                        @PathParam("questionId") Long questionId,
                        @QueryParam("insertAtIndex") Long insertAtIndex) {
                return questionService.duplicateQuestion(quizzId, questionId, insertAtIndex)
                                .map(question -> Response.ok(new QuestionApiResponse(question)).build());
        }
}
