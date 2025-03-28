package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.exception.file.FileDeleteException;
import fr.cgi.learninghub.flashquizz.exception.question.*;
import fr.cgi.learninghub.flashquizz.exception.quizz.QuizzDuplicateException;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.OrderQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.smallrye.mutiny.Uni;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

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
                .chain(quizz -> questionRepository.getMaxOrderNum(quizzId)
                        .onItem().transform(maxOrderNum -> {
                            Long newOrderNum = maxOrderNum != null ? maxOrderNum + 1 : 1L;
                            createQuestionRequest.setOrderNum(newOrderNum);
                            return new Question(createQuestionRequest, quizz);
                        }))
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
                            if (updateQuestionRequest.getOrderNum() != null &&
                                    !updateQuestionRequest.getOrderNum().equals(question.getOrderNum())) {

                                // vérifier que l'orderNum est dans les limites valides
                                return questionRepository.getMaxOrderNum(quizzId)
                                    .chain(maxOrderNum -> {
                                        Long targetOrderNum = updateQuestionRequest.getOrderNum();

                                        if (targetOrderNum < 1 || targetOrderNum > maxOrderNum) {
                                            return Uni.createFrom().failure(
                                                    new QuestionInvalidOrderNumException()
                                            );
                                        }

                                        // réorganisation les questions
                                        return questionRepository.reorderQuestions(
                                                quizzId,
                                                questionId,
                                                question.getOrderNum(),
                                                targetOrderNum
                                        )
                                        .chain(() -> processMediaAndUpdate(question, updateQuestionRequest));
                                    });
                            } else {
                                return processMediaAndUpdate(question, updateQuestionRequest);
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

    private Uni<Question> processMediaAndUpdate(Question question, UpdateQuestionRequest updateQuestionRequest) {
        if (updateQuestionRequest.getMediaFile() != null || updateQuestionRequest.isDeleteMediaFile()) {
            return deleteFileIfNoDuplicate(question)
                    .chain(() -> questionRepository.updateQuestion(question, updateQuestionRequest));
        } else {
            return questionRepository.updateQuestion(question, updateQuestionRequest);
        }
    }

    public Uni<Void> deleteQuestion(Long quizzId, Long questionId) {
        return this.getQuestionById(quizzId, questionId)
                .chain(question -> securityHelper.checkOwnership(question)
                        .chain(() -> {
                            // stocker l'ordre de la question qu'on va supprimer
                            Long deletedQuestionOrderNum = question.getOrderNum();

                            Uni<Boolean> deleteOperation;
                            if (question.getMediaFile() != null) {
                                deleteOperation = deleteFileIfNoDuplicate(question).chain(() -> questionRepository.deleteQuestion(questionId));
                            } else {
                                deleteOperation = questionRepository.deleteQuestion(questionId);
                            }

                            // après la suppression, réordonner les autres questions
                            return deleteOperation
                                    .chain(wasSuccessful -> {
                                        if (!wasSuccessful) {
                                            return Uni.createFrom().failure(
                                                    new QuestionNotFoundException()
                                            );
                                        }

                                        // réorganiser les questions qui avaient un ordre supérieur à la question supprimée
                                        return questionRepository.decrementOrderNumAfterDeletion(quizzId, deletedQuestionOrderNum);
                                    });
                        }))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "deleteQuestion",
                                String.format("Failed to delete question %d", questionId),
                                new QuestionDeleteException()
                        ));
    }

    public Uni<Void> orderQuestion(Long quizzId, Long questionId, OrderQuestionRequest orderQuestionRequest) {
        return this.getQuestionById(quizzId, questionId)
                .chain(question -> securityHelper.checkOwnership(question)
                        .chain(() -> {
                            Long targetOrderNum = orderQuestionRequest.getOrderNum();
                            Long currentOrderNum = question.getOrderNum();

                            // vérifier si l'ordre est valide
                            return questionRepository.getMaxOrderNum(quizzId)
                                    .chain(Unchecked.function(maxOrderNum -> {
                                        if (targetOrderNum < 1 || targetOrderNum > maxOrderNum) {
                                            return Uni.createFrom().failure(
                                                    new QuestionInvalidOrderNumException()
                                            );
                                        }

                                        UpdateQuestionRequest updateRequest = new UpdateQuestionRequest();
                                        updateRequest.setOrderNum(targetOrderNum);

                                        return questionRepository.reorderQuestions(quizzId, questionId, currentOrderNum, targetOrderNum)
                                                .chain(() -> questionRepository.updateQuestion(question, updateRequest))
                                                .replaceWithVoid();
                                    }));
                        }))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "orderQuestion",
                                String.format("Failed to reorder question %d", questionId),
                                new QuestionUpdateException()
                        )
                );
    }

    public Uni<Void> duplicateQuestions(List<Question> originalQuestions, Quizz targetQuizz) {
        if (originalQuestions == null || originalQuestions.isEmpty()) {
            return Uni.createFrom().voidItem();
        }

        List<Question> sortedQuestions = new ArrayList<>(originalQuestions);
        sortedQuestions.sort(Comparator.comparing(Question::getOrderNum));

        return duplicateQuestionsSequentially(sortedQuestions, targetQuizz, 0);
    }

    private Uni<Void> duplicateQuestionsSequentially(List<Question> originalQuestions, Quizz targetQuizz, int index) {
        if (index >= originalQuestions.size()) {
            return Uni.createFrom().voidItem();
        }

        Question originalQuestion = originalQuestions.get(index);
        Question duplicatedQuestion = originalQuestion.duplicate(targetQuizz);

        return createQuestionEntity(duplicatedQuestion)
            .chain(savedQuestion -> duplicateQuestionsSequentially(originalQuestions, targetQuizz, index + 1))
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "duplicateQuizz",
                        String.format("Failed to duplicate quizz %d", targetQuizz.getId()),
                        new QuizzDuplicateException()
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
