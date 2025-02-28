package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.exception.question.*;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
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
    @Inject
    FilesService filesService;

    public Uni<Question> createQuestion(CreateQuestionRequest createQuestionRequest, Long quizzId) {
        return quizzService.getQuizzById(quizzId)
                .map(quizz -> new Question(createQuestionRequest, quizz))
                .flatMap(this::createQuestionEntity);
    }

    private Uni<Question> createQuestionEntity(Question question){
        return questionRepository.createQuestion(question)
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "createQuestionEntity",
                                "Failed to create question",
                                new QuestionCreateException()
                        )
                );
    }

    public Uni<Question> getQuestionById(Long quizzId, Long questionId) {
        return quizzService.getQuizzById(quizzId)
                .chain(quizz -> securityHelper.checkOwnership(quizz).chain(() -> Uni.createFrom().item(
                        quizz.getQuestions().
                                stream().
                                filter(question -> question.getId().equals(questionId)).findFirst().orElse(null))))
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
                .chain(quizz -> securityHelper.checkOwnership(quizz).chain(() -> Uni.createFrom().item(quizz.getQuestions())))
                .onFailure().recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getAllQuestion",
                                "Failed to get all questions",
                                new GetAllQuestionsException()
                        )
                );
    }

    public Uni<Question> updateQuestion(Long quizzId, Long questionId, UpdateQuestionRequest updateQuestionRequest) {
        return this.getQuestionById(quizzId, questionId)
                .chain(question -> securityHelper.checkOwnership(question)
                        .chain(() -> {
                            if (updateQuestionRequest.getMediaFile() != null || updateQuestionRequest.isDeleteMediaFile()) {
                                return deleteFileIfNoDuplicate(question)
                                        .chain(() -> questionRepository.updateQuestion(question, updateQuestionRequest));
                            } else {
                                return questionRepository.updateQuestion(question, updateQuestionRequest);
                            }
                        }))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "updateQuestion",
                                "Failed to update question",
                                new QuestionUpdateException()
                        )
                );
    }

    public Uni<Void> deleteQuestion(Long quizzId, Long questionId) {
        return this.getQuestionById(quizzId, questionId)
            .chain(question -> securityHelper.checkOwnership(question)
                .chain(() -> {
                    if (question.getMediaFile() != null) {
                        return deleteFileIfNoDuplicate(question).chain(() -> questionRepository.deleteQuestion(questionId));
                    } else {
                        return questionRepository.deleteQuestion(questionId);
                    }
                }))
            .chain(wasSuccessful -> {
                if (!wasSuccessful) {
                    throw new QuestionNotFoundException();
                }
                return Uni.createFrom().voidItem();
            })
            .replaceWithVoid()
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                    this.getClass().getSimpleName(),
                    "deleteQuestion",
                    String.format("Failed to delete question %d", questionId),
                    new QuestionDeleteException()
                ));
    }

    private Uni<Void> deleteFileIfNoDuplicate(Question question){
        return questionRepository.getQuestionCountByFiles(question)
                .chain(count -> filesService.deleteFile(count, question.getMediaFile()))
                .replaceWithVoid()
                .onFailure()
                .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(), "deleteFileIfNoDuplicate", "Failed to delete ImageFile", err, new FileDeleteException()));
    }
}
