package fr.cgi.learninghub.flashquizz.service;


import fr.cgi.learninghub.flashquizz.entities.QuestionResponse;
import fr.cgi.learninghub.flashquizz.exception.response.ResponseCreateException;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import fr.cgi.learninghub.flashquizz.repository.QuestionResponseRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@Transactional
@ApplicationScoped
public class QuestionResponseService {

    @Inject
    QuestionResponseRepository questionResponseRepository;

    @Inject
    QuestionService questionService;


    private static final Logger log = Logger.getLogger(QuestionResponseService.class);


    public Uni<QuestionResponse> createResponse(CreateResponseBody createQuestionBody, Long quizzId, Long questionId) {
        return questionService.getQuestionById(quizzId, questionId)
                .chain(question -> Uni.createFrom().item(new QuestionResponse(createQuestionBody,  question)))
                .flatMap(this::createResponseEntity);
    }

    private Uni<QuestionResponse> createResponseEntity(QuestionResponse questionResponse){
        return questionResponseRepository.createResponse(questionResponse)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "createResponseEntity", "Failed to create response", err, new ResponseCreateException()));
    }


}
