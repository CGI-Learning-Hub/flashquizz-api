package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.exception.question.QuestionCreateException;
import fr.cgi.learninghub.flashquizz.exception.question.QuestionNotFoundException;
import fr.cgi.learninghub.flashquizz.exception.quizz.QuizzNotFoundException;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionBody;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import fr.cgi.learninghub.flashquizz.repository.QuizzRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;
import io.smallrye.mutiny.Uni;

@Transactional
@ApplicationScoped
public class QuestionService {

    @Inject
    QuizzService quizzService;
    @Inject
    QuestionRepository questionRepository;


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

    public Uni<Question> getQuestionById(Long questionId) {
        return questionRepository.getQuestionById(questionId)
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "getQuestionById", "Failed to get question", err, new QuestionNotFoundException()));
    }

}
