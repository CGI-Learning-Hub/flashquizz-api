package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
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
        boolean isMovingUp = currentOrderNum < targetOrderNum;
        return Uni.createFrom().item(() -> {
            String query1 = isMovingUp
                ? "orderNum = orderNum - 1 WHERE quizz.id = :quizzId AND orderNum > :currentOrderNum AND orderNum <= :targetOrderNum AND id != :questionId"
                : "orderNum = orderNum + 1 WHERE quizz.id = :quizzId AND orderNum >= :targetOrderNum AND orderNum < :currentOrderNum AND id != :questionId";

            Parameters param1 = Parameters.with(Field.QUIZZ_ID, quizzId)
                .and(Field.CURRENT_ORDER_NUM, currentOrderNum)
                .and(Field.TARGET_ORDER_NUM, targetOrderNum)
                .and(Field.QUESTION_ID, questionId);

            String query2 = "orderNum = :targetOrderNum WHERE id = :questionId";

            Parameters param2 = Parameters.with(Field.TARGET_ORDER_NUM, targetOrderNum)
                .and(Field.QUESTION_ID, questionId);

            update(query1, param1);
            update(query2, param2);

            return null;
        }).replaceWithVoid().runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }


}
