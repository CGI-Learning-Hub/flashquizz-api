package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.Date;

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
        return Uni.createFrom().item(() -> {
            Question q = findById(questionId);
            if (q == null)
                return false;
            q.setDeletedAt(new Date());
            return true;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getQuestionCountByFiles(Question question) {
        return Uni.createFrom().item(() -> Question.find(Field.MEDIA_FILE, question.getMediaFile()).count())
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getMaxOrderNum(Long quizzId) {
        return Uni.createFrom().item(() -> {
            Long max = getEntityManager()
                    .createQuery(
                            "SELECT COALESCE(MAX(q.orderNum), 0) FROM Question q WHERE q.quizz.id = :quizzId AND q.deletedAt IS NULL",
                            Long.class)
                    .setParameter("quizzId", quizzId)
                    .getSingleResult();
            return max;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Void> decrementOrderNumAfterDeletion(Long quizzId, Long deletedOrderNum) {
        return Uni.createFrom().item(() -> {
            update(
                    "orderNum = orderNum - 1 WHERE quizz.id = ?1 AND deletedAt IS NULL AND orderNum > ?2",
                    quizzId, deletedOrderNum);
            return null;
        }).replaceWithVoid().runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Void> reorderQuestions(Long quizzId, Long questionId, Long currentOrderNum, Long targetOrderNum) {
        boolean isMovingUp = currentOrderNum < targetOrderNum;
        return Uni.createFrom().item(() -> {
            String query1 = isMovingUp
                    ? "orderNum = orderNum - 1 WHERE quizz.id = :quizzId AND deletedAt IS NULL " +
                            "AND orderNum > :currentOrderNum AND orderNum <= :targetOrderNum AND id != :questionId"
                    : "orderNum = orderNum + 1 WHERE quizz.id = :quizzId AND deletedAt IS NULL " +
                            "AND orderNum >= :targetOrderNum AND orderNum < :currentOrderNum AND id != :questionId";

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

    public Uni<Long> countActiveQuestions(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NULL";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = Parameters.with("start", start);
            }

            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countDeletedQuestions(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NOT NULL";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = Parameters.with("start", start);
            }

            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countDistinctQuizzWithActiveQuestions(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "SELECT COUNT(DISTINCT q.quizz.id) " +
                    "FROM Question q " +
                    "WHERE q.deletedAt IS NULL";
            if (start != null) {
                query += " AND q.creationDate >= :start";
            }

            if (end != null) {
                query += " AND q.creationDate < :end";
            }

            TypedQuery<Long> typedQuery = getEntityManager().createQuery(query, Long.class);

            if (start != null) {
                typedQuery.setParameter("start", start);
            }
            if (end != null) {
                typedQuery.setParameter("end", end);
            }

            return typedQuery.getSingleResult();
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Question> getQuestionByIdWithLock(Long quizzId, Long questionId) {
        return Uni.createFrom().item(() -> {
            TypedQuery<Question> tq = getEntityManager().createQuery(
                    "SELECT q FROM Question q WHERE q.id = :questionId AND q.quizz.id = :quizzId",
                    Question.class);
            tq.setParameter("questionId", questionId);
            tq.setParameter("quizzId", quizzId);
            tq.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            return tq.getSingleResult();
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
