package fr.cgi.learninghub.flashquizz.resource;


import fr.cgi.learninghub.flashquizz.constant.Token;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionBody;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionBody;
import fr.cgi.learninghub.flashquizz.model.question.ResponseQuestion;
import fr.cgi.learninghub.flashquizz.service.QuestionService;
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
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Path("/quizz/{quizzId}/questions")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Question", description = "This API is used to manage questions")
@OpenAPIDefinition(
        info = @Info(
                title = "Question API",
                version = "1.0.0",
                description = "This API is used to manage questions"
        )
)
@Transactional
@Authenticated
@RequestScoped
public class QuestionResource {

    @Inject
    QuestionService questionService;
    @Inject
    JsonWebToken jwt;


    @GET
    @Operation(description = "Retrieve all questions for a specific quiz")
    @APIResponse(responseCode = "200", description = "Successful operation",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ResponseQuestion.class, type = SchemaType.ARRAY)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<List<ResponseQuestion>> getQuestions(@PathParam("quizzId") Long quizzId) {
        CreateResponseBody mockResponse = new CreateResponseBody();
        mockResponse.setTitle("Ma réponse");
        mockResponse.setCorrect(true);


        ResponseQuestion mockQuestion = new ResponseQuestion();
        mockQuestion.setId(1L);
        mockQuestion.setType(QuestionType.UNIQUE);
        mockQuestion.setOrderNum(1);
        mockQuestion.setTitle("Ma première Questions");
        mockQuestion.setTime(0);
        mockQuestion.setPoll(true);
        mockQuestion.setPoints(true);
        mockQuestion.setQuestionText("L'intitulé de la question");
        mockQuestion.setMedia("image.url");
        mockQuestion.setResponses(Collections.singletonList(mockResponse));


        List<ResponseQuestion> mockList = Collections.singletonList(mockQuestion);
        return Uni.createFrom().item(mockList);
    }

    @GET
    @Path("/{questionId}")
    @Operation(description = "Retrieve a specific question by ID for a quiz")
    @APIResponse(responseCode = "200", description = "Successful operation",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = ResponseQuestion.class)))
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    public Uni<ResponseQuestion> getQuestionById(@PathParam("quizzId") Long quizzId,
                                         @PathParam("questionId") Long questionId) {
        CreateResponseBody mockResponse = new CreateResponseBody();
        mockResponse.setTitle("Ma réponse");
        mockResponse.setCorrect(true);


        ResponseQuestion mockQuestion = new ResponseQuestion();
        mockQuestion.setId(questionId);
        mockQuestion.setType(QuestionType.UNIQUE);
        mockQuestion.setOrderNum(1);
        mockQuestion.setTitle("Ma première Questions");
        mockQuestion.setTime(0);
        mockQuestion.setPoll(true);
        mockQuestion.setPoints(true);
        mockQuestion.setQuestionText("L'intitulé de la question");
        mockQuestion.setMedia("image.url");
        mockQuestion.setResponses(Collections.singletonList(mockResponse));


        return Uni.createFrom().item(mockQuestion);
    }


    @POST
    @Operation(description = "Create a new question for a specific quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Uni<Response> createQuestion(@PathParam("quizzId") Long quizzId,
                                        @Valid CreateQuestionBody createQuestionBody) {
        Optional<String> userId = jwt.claim(Token.CLAIM_SUB);

        if (userId.isEmpty()) {
            return Uni.createFrom().failure(new UnauthorizedException());
        }

        return questionService.createQuestion(createQuestionBody, quizzId)
                .replaceWith(Response.noContent().build());
    }

    @PUT
    @Path("/{questionId}")
    @Operation(description = "Update a specific question by ID for a quiz")
    @APIResponse(responseCode = "204", description = "No Content")
    @APIResponse(responseCode = "400", description = "Bad Request")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "500", description = "Internal Server Error")
    @Consumes(MediaType.APPLICATION_JSON)
    public Uni<Response> updateQuestion(@PathParam("quizzId") Long quizzId,
                                        @PathParam("questionId") Long questionId,
                                        @Valid UpdateQuestionBody updatedQuestion) {

        return Uni.createFrom().item(Response.noContent().build());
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

        return Uni.createFrom().item(Response.noContent().build());
    }
}
