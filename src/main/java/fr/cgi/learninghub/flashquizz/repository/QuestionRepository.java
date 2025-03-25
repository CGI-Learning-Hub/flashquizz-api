package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class QuestionRepository implements PanacheRepository<Question> {

    public Uni<Question> createQuestion(Question question) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(question);
            return question;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Question> updateQuestion(Question oldQuestion, UpdateQuestionRequest updateRequest) {
        return Uni.createFrom().item(() -> {
            oldQuestion.update(updateRequest);
            return oldQuestion;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> deleteQuestion(Long questionId) {
        return Uni.createFrom().item(() -> delete(Field.ID, questionId) > 0)
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getQuestionCountByFiles(Question question) {
        return Uni.createFrom().item(() -> Question.find(Field.MEDIA_FILE, question.getMediaFile()).count())
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getMaxOrderNum(Long quizzId) {
        return Uni.createFrom().item(() ->
                count("quizz.id = ?1", quizzId)
        ).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Void> decrementOrderNumAfterDeletion(Long quizzId, Long deletedOrderNum) {
        return Uni.createFrom().item(() -> {
            update(
                    "orderNum = orderNum - 1 WHERE quizz.id = ?1 AND orderNum > ?2",
                    quizzId, deletedOrderNum
            );
            return null;
        }).replaceWithVoid().runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Void> reorderQuestions(Long quizzId, Long questionId, Long currentOrderNum, Long targetOrderNum) {
        return Uni.createFrom().item(() -> {
            if (currentOrderNum < targetOrderNum) {
                // déplacer vers le bas : décaler les questions entre current+1 et target vers le haut
                update(
                        "orderNum = orderNum - 1 WHERE quizz.id = ?1 AND orderNum > ?2 AND orderNum <= ?3 AND id != ?4",
                        quizzId, currentOrderNum, targetOrderNum, questionId
                );
            } else if (currentOrderNum > targetOrderNum) {
                // déplacer vers le haut: décaler les questions entre target et current-1 vers le bas
                update(
                        "orderNum = orderNum + 1 WHERE quizz.id = ?1 AND orderNum >= ?2 AND orderNum < ?3 AND id != ?4",
                        quizzId, targetOrderNum, currentOrderNum, questionId
                );
            }
            return null;
        }).replaceWithVoid().runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
