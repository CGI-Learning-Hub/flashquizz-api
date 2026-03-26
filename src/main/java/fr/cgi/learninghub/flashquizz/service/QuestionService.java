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
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import fr.cgi.learninghub.flashquizz.repository.QuestionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.smallrye.mutiny.Uni;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Transactional
@ApplicationScoped
public class QuestionService {

  @Inject
  QuizzService quizzService;
  @Inject
  QuestionRepository questionRepository;
  @Inject
  SecurityHelper securityHelper;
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

  private Uni<Question> createQuestionEntity(Question question) {
    return questionRepository.createQuestion(question)
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "createQuestionEntity",
                "Failed to create question",
                new QuestionCreateException()));
  }

  public Uni<Question> getQuestionById(Long quizzId, Long questionId) {
    return quizzService.getQuizzById(quizzId)
        .chain(quizz -> securityHelper.checkOwnership(quizz)
            .chain(() -> Uni.createFrom().item(
                quizz.getQuestions()
                    .stream()
                    .filter(question -> {
                      return question.getId().equals(
                          questionId);
                    })
                    .findFirst().orElse(null))))
        .onItem().ifNull().failWith(new QuestionNotFoundException())
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "getQuestionById",
                "Failed to get questions",
                new GetQuestionByIdException()));
  }

  public Uni<List<Question>> getAllQuestion(Long quizzId) {
    return quizzService.getQuizzById(quizzId)
        .chain(quizz -> securityHelper.checkOwnership(quizz)
            .chain(() -> Uni.createFrom().item(() -> {
              List<Question> visibles = (quizz.getQuestions() == null)
                  ? List.of()
                  : quizz.getQuestions().stream()
                      .filter(q -> q.getDeletedAt() == null)
                      .toList();
              return visibles;
            })))
        .onFailure().recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "getAllQuestion",
                "Failed to get all questions",
                new GetAllQuestionsException()));
  }

  public Uni<Question> updateQuestion(Long quizzId, Long questionId,
      UpdateQuestionRequest updateQuestionRequest) {
    return this.getQuestionById(quizzId, questionId)
        .call(question -> securityHelper.checkOwnership(question))
        .chain(question -> questionRepository.updateQuestion(question, updateQuestionRequest))
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "updateQuestion",
                "Failed to update question",
                new QuestionUpdateException()));
  }

  public Uni<Void> deleteQuestion(Long quizzId, Long questionId) {
    return this.getQuestionById(quizzId, questionId)
        .call(question -> securityHelper.checkOwnership(question))
        .chain(question -> {
          Long deletedQuestionOrderNum = question.getOrderNum();

          Uni<Boolean> deleteOperation;
          if (question.getMediaFile() != null) {
            deleteOperation = deleteFileIfNoDuplicate(question)
                .chain(() -> questionRepository
                    .deleteQuestion(questionId));
          } else {
            deleteOperation = questionRepository.deleteQuestion(questionId);
          }

          return deleteOperation
              .chain(wasSuccessful -> {
                if (!wasSuccessful) {
                  return Uni.createFrom().failure(
                      new QuestionNotFoundException());
                }

                return questionRepository
                    .decrementOrderNumAfterDeletion(quizzId,
                        deletedQuestionOrderNum);
              });
        })
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "deleteQuestion",
                String.format("Failed to delete question %d",
                    questionId),
                new QuestionDeleteException()));
  }

  private boolean isValidOrderNum(Long orderNum, Long maxOrderNum) {
    return orderNum != null && maxOrderNum != null && orderNum > 0 && orderNum <= maxOrderNum;
  }

  private Uni<Void> validateAndReorderQuestion(Question question, Long quizzId, Long questionId,
      Long targetOrderNum) {
    Long currentOrderNum = question.getOrderNum();
    return questionRepository.getMaxOrderNum(quizzId)
        .chain((maxOrderNum) -> {
          if (!isValidOrderNum(targetOrderNum, maxOrderNum))
            return Uni.createFrom().failure(new QuestionInvalidOrderNumException());

          return questionRepository
              .reorderQuestions(quizzId, questionId, currentOrderNum,
                  targetOrderNum)
              .replaceWithVoid();
        })
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "validateAndReorderQuestion",
                String.format("Failed to reorder question %d",
                    questionId),
                new QuestionUpdateException()));
  }

  public Uni<Void> orderQuestion(Long quizzId, Long questionId, Long targetOrderNum) {
    return this.getQuestionById(quizzId, questionId)
        .call(question -> securityHelper.checkOwnership(question))
        .chain((question) -> validateAndReorderQuestion(question, quizzId, questionId,
            targetOrderNum))
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "orderQuestion",
                String.format("Failed to order question %d",
                    questionId),
                new QuestionUpdateException()));
  }

  public Uni<Void> duplicateQuestions(List<Question> originalQuestions, Quizz targetQuizz) {
    if (originalQuestions == null || originalQuestions.isEmpty()) {
      return Uni.createFrom().voidItem();
    }

    List<Question> sortedQuestions = new ArrayList<>(originalQuestions);
    sortedQuestions.sort(Comparator.comparing(Question::getOrderNum));

    return duplicateQuestionsSequentially(sortedQuestions, targetQuizz, 0);
  }

  private Uni<Void> duplicateQuestionsSequentially(List<Question> originalQuestions, Quizz targetQuizz,
      int index) {
    if (index >= originalQuestions.size()) {
      return Uni.createFrom().voidItem();
    }

    Question originalQuestion = originalQuestions.get(index);
    Question duplicatedQuestion = originalQuestion.duplicate(targetQuizz);

    return createQuestionEntity(duplicatedQuestion)
        .chain(savedQuestion -> duplicateQuestionsSequentially(originalQuestions, targetQuizz,
            index + 1))
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "duplicateQuizz",
                String.format("Failed to duplicate quizz %d",
                    targetQuizz.getId()),
                new QuizzDuplicateException()));
  }

  private Uni<Void> deleteFileIfNoDuplicate(Question question) {
    return questionRepository.getQuestionCountByFiles(question)
        .chain(count -> filesService.deleteFile(count, question.getMediaFile()))
        .replaceWithVoid()
        .onFailure()
        .recoverWithUni(err -> LogHelper.handleFailure(this.getClass().getSimpleName(),
            "deleteFileIfNoDuplicate", "Failed to delete ImageFile", err,
            new FileDeleteException()));
  }

  public Uni<Question> getQuestionByIdWithLock(Long quizzId, Long questionId) {
    return questionRepository.getQuestionByIdWithLock(quizzId, questionId)
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "getQuestionByIdWithLock",
                "Failed to get question with lock",
                new QuestionNotFoundException()));
  }

  public Uni<Question> duplicateQuestion(Long quizzId, Long questionId, Long insertAtIndex) {
    return this.getQuestionById(quizzId, questionId)
        .call(question -> securityHelper.checkOwnership(question))
        .chain(originalQuestion -> quizzService.getQuizzById(quizzId)
            .chain(quizz -> questionRepository.getMaxOrderNum(quizzId)
                .chain(maxOrderNum -> {
                  Long targetOrderNum = insertAtIndex != null
                      ? insertAtIndex
                      : maxOrderNum + 1;
                  if (targetOrderNum < 1) {
                    targetOrderNum = 1L;
                  }
                  if (targetOrderNum > maxOrderNum + 1) {
                    targetOrderNum = maxOrderNum + 1;
                  }

                  final Long finalTargetOrderNum = targetOrderNum;

                  return questionRepository
                      .incrementOrderNumForInsertion(
                          quizzId,
                          finalTargetOrderNum)
                      .chain(() -> {
                        Question duplicatedQuestion = originalQuestion
                            .duplicate(quizz);
                        duplicatedQuestion
                            .setOrderNum(finalTargetOrderNum);
                        return createQuestionEntity(
                            duplicatedQuestion);
                      });
                })))
        .onFailure()
        .recoverWithUni(
            UniFailureHelper.recoverFailureWithLog(
                this.getClass().getSimpleName(),
                "duplicateQuestion",
                String.format("Failed to duplicate question %d",
                    questionId),
                new QuestionDuplicateException()));
  }
}
