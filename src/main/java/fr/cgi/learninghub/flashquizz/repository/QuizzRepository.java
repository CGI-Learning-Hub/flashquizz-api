package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constants.Field;
import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.model.ResponseHomeQuizz;
import fr.cgi.learninghub.flashquizz.resource.QuizzResource;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class QuizzRepository implements PanacheRepository<Quizz> {

    private static final Logger log = Logger.getLogger(QuizzResource.class);

    @Transactional
    public Uni<Quizz> createQuizz(Quizz quizz) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(quizz);
            return quizz;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    @Transactional
    public Uni<Quizz> getQuizzById(Long quizzId) {
        return Uni.createFrom().item(() -> (Quizz) Quizz.findById(quizzId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<List<ResponseHomeQuizz>> listAllQuizz(Boolean deleted, String search, Integer page, Integer limit, String userId) {
        String query = "SELECT DISTINCT q FROM Quizz q WHERE q.authorId = :userId";
        Parameters params = Parameters.with(Field.USER_ID, userId);

        if (search != null && !search.isEmpty()) {
            List<String> searchKeywords = Arrays.stream(search.split(" "))
                    .map(keyword -> "%" + keyword.toLowerCase() + "%")
                    .toList();

            query += " AND (";
            for (int i = 0; i < searchKeywords.size(); i++) {
                if (i > 0) query += " OR ";
                query += "LOWER(q.title) LIKE :keyword" + i;
                params = params.and(Field.KEYWORD + i, searchKeywords.get(i));
            }
            query += ")";
        }

        if (deleted != null) {
            query += " AND q.isDeleted = :deleted";
            params = params.and(Field.DELETED, deleted);
        }

        PanacheQuery<Quizz> panacheQuery = find(query, params);
        panacheQuery.page(page, limit);

        return Uni.createFrom()
            .item(panacheQuery::list)
            .map(quizzes -> quizzes.stream()
                    .map(quizz -> new ResponseHomeQuizz(quizz, quizz.getQuestions().size()))
                    .toList()
            );
    }
}
