package fr.cgi.learninghub.flashquizz.repository;

import java.time.Instant;
import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.model.gameQuestion.UpdateGameQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GameQuestionRepository implements PanacheRepository<GameQuestion> {
    public Uni<GameQuestion> createGameQuestion(GameQuestion gameQuestion) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(gameQuestion);
            return gameQuestion;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<GameQuestion> getGameQuestionById(Long gameQuestionId) {
        return Uni.createFrom().item(() -> findById(gameQuestionId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<GameQuestion> updateGameQuestion(GameQuestion oldGameQuestion, UpdateGameQuestionRequest updateGameQuestionRequest) {
        return Uni.createFrom().item(() -> {
            oldGameQuestion.update(updateGameQuestionRequest);
            return oldGameQuestion;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public GameQuestion getGameCurrentQuestion(Long gameId, Long orderNum) {
        GameQuestion gq = find(
            "select gq from GameQuestion gq " +
            "join fetch gq.question quest " +
            "where gq.game.id = ?1 and gq.orderNum = ?2" +
            "and quest.deletedAt IS NULL",
            gameId, orderNum
        ).firstResult();

        if (gq != null) {
            // initialise choices
            gq.getQuestion().getChoices().size();
        }
        return gq;
    }

    public int updateBeginDate(Long questionId, Instant beginDate) {
        return getEntityManager()
            .createQuery("UPDATE GameQuestion g SET g.beginDate = :bd WHERE g.id = :id")
            .setParameter("bd", beginDate)
            .setParameter("id", questionId)
            .executeUpdate();
    }

    public List<Choice> getWebsocketChoices(Long gameQuestionId) {
        return getEntityManager()
            .createQuery(
                "SELECT DISTINCT c " +
                "FROM   GameQuestion g " +
                "  JOIN g.question q " +
                "  JOIN q.choices    c " +
                "WHERE  g.id = :id " +
                "AND  q.deletedAt IS NULL",
                    Choice.class
            )
            .setParameter("id", gameQuestionId)
            .getResultList();
    }
}
