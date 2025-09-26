package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.model.quizz.HomeQuizzApiResponse;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;

@ApplicationScoped
@Transactional
public class QuizzRepository implements PanacheRepository<Quizz> {
    public Uni<Quizz> createQuizz(Quizz quizz) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(quizz);
            return quizz;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Quizz> getQuizzById(Long quizzId) {
        return Uni.createFrom().item(() ->
                (Quizz) find("""
             SELECT DISTINCT q
             FROM Quizz q
             LEFT JOIN FETCH q.questions
             WHERE q.id = ?1 AND q.deletedAt IS NULL
             """, quizzId).singleResult()
        ).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Quizz> updateQuizz(Quizz oldQuizz, Quizz newQuizz) {
        return Uni.createFrom().item(() -> {
            oldQuizz.update(newQuizz);
            return oldQuizz;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> getQuizzCountByFiles(Quizz quizz) {
        return Uni.createFrom().item(() -> Quizz.find(Field.IMAGE, quizz.getImage()).count())
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<List<HomeQuizzApiResponse>> listAllQuizz(Boolean trash, String search, Integer page, Integer limit, String userId) {
        String query = "SELECT q FROM Quizz q WHERE q.authorId = :userId AND q.deletedAt IS NULL";
        Parameters params = Parameters.with(Field.USER_ID, userId);

        if (search != null && !search.isEmpty()) {
            query += " AND LOWER(q.title) LIKE :search";
            params = params.and(Field.SEARCH, "%" + search.toLowerCase() + "%");
        }

        if (trash != null) {
            query += " AND q.isTrash = :trash";
            params = params.and(Field.TRASH, trash);
        } else {
            query += " AND q.isTrash = false";
        }

        query += " ORDER BY q.modificationDate DESC NULLS LAST, q.creationDate DESC, q.id DESC";

        PanacheQuery<Quizz> panacheQuery = find(query, params);
        panacheQuery.page(page, limit);

        return Uni.createFrom()
            .item(panacheQuery::list)
            .map(quizzes -> quizzes.stream()
                    .map(HomeQuizzApiResponse::new)
                    .toList()
            );
    }

    public Uni<Long> countAllNotDeleted(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NULL";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = (params == null) ? Parameters.with("start", start) : params.and("start", start);
            }
            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countPrivateNotDeleted(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NULL AND isPublic = false";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = (params == null) ? Parameters.with("start", start) : params.and("start", start);
            }
            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countPublicNotDeleted(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NULL AND isPublic = true";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = (params == null) ? Parameters.with("start", start) : params.and("start", start);
            }
            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countDeleted(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "deletedAt IS NOT NULL";
            Parameters params = null;

            if (start != null) {
                query += " AND creationDate >= :start";
                params = (params == null) ? Parameters.with("start", start) : params.and("start", start);
            }
            if (end != null) {
                query += " AND creationDate < :end";
                params = (params == null) ? Parameters.with("end", end) : params.and("end", end);
            }

            return (params == null) ? count(query) : count(query, params);
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
