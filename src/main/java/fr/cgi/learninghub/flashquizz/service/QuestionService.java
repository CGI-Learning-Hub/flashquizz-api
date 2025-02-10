package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.QuestionResponse;
import fr.cgi.learninghub.flashquizz.exception.question.GetAllQuestionsException;
import fr.cgi.learninghub.flashquizz.exception.question.GetQuestionByIdException;
import fr.cgi.learninghub.flashquizz.exception.question.QuestionCreateException;
import fr.cgi.learninghub.flashquizz.exception.question.QuestionNotFoundException;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionBody;
import fr.cgi.learninghub.flashquizz.model.question.ResponseQuestion;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;
import io.smallrye.mutiny.Uni;

import java.util.List;

@Transactional
@ApplicationScoped
public class QuestionService {

    @Inject
    QuizzService quizzService;
    @Inject
    QuestionRepository questionRepository;
    @Inject
    SecurityHelper  securityHelper;


    private static final Logger log = Logger.getLogger(QuestionService.class);

    public Uni<Question> createQuestion(CreateQuestionBody createQuestionBody, Long quizzId) {
        return quizzService.getQuizzById(quizzId)
                .chain(quizz -> Uni.createFrom().item(new Question(createQuestionBody, quizz)))
                .flatMap(this::createQuestionEntity);
    }

    private Uni<Question> createQuestionEntity(Question question){
        return questionRepository.createQuestion(question)
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "createQuestionEntity", "Failed to create question", err, new QuestionCreateException()));
    }

    public Uni<Question> getQuestionById(Long quizzId, Long questionId) {
        return quizzService.getQuizzById(quizzId)
                .map(quizz -> {
                    securityHelper.checkOwnership(quizz);
                    return quizz.getQuestions().
                            stream().
                            filter(question -> question.getId().equals(questionId)).findFirst().orElse(null);
                })
                .onItem().ifNull().failWith(new QuestionNotFoundException())
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getQuestionById",
                                "Failed to get questions",
                                new GetQuestionByIdException()
                        )
                );
    }

    public Uni<List<Question>> getAllQuestion(Long quizzId) {
        return quizzService.getQuizzById(quizzId)
                .map(quizz -> {
                    securityHelper.checkOwnership(quizz);
                    return quizz.getQuestions();
                })
                .onFailure().recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getAllQuestion",
                                "Failed to get all questions",
                                new GetAllQuestionsException()
                        )
                );
    }
}
