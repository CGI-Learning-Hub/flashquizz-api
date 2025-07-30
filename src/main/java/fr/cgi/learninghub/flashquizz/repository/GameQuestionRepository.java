package fr.cgi.learninghub.flashquizz.repository;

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
            "where gq.game.id = ?1 and gq.orderNum = ?2",
            gameId, orderNum
        ).firstResult();

        if (gq != null) {
            // initialise choices
            gq.getQuestion().getChoices().size();
        }
        return gq;
    }
}
