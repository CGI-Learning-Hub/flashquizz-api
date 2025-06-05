package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.model.game.GameApiResponse;
import fr.cgi.learninghub.flashquizz.model.game.UpdateGameRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Objects;

@ApplicationScoped
@Transactional
public class GameRepository implements PanacheRepository<Game> {
    public Uni<Game> createGame(Game game) {
        return Uni.createFrom().item(() -> {
            persistAndFlush(game);
            return game;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Game> getGameById(Long gameId) {
        return Uni.createFrom().item(() -> findById(gameId))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Game> getGameByCode(String code) {
        return Uni.createFrom().item(() -> find("code", code).firstResultOptional())
                .map(optional -> optional.orElse(null))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<List<Game>> findByQuizzId(Long quizzId) {
        return Uni.createFrom().item(() ->
                list("quizz.id", quizzId)
        ).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Game> updateGame(Game oldGame, UpdateGameRequest updateRequest) {
        return Uni.createFrom().item(() -> {
            oldGame.update(updateRequest);
            return oldGame;
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> deleteGame(Long gameId) {
        return Uni.createFrom().item(() -> delete(Field.ID, gameId) > 0)
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Boolean> existsActiveGame(Long quizzId) {
        return Uni.createFrom().item(() -> count("quizz.id = ?1 and finishedDate is null", quizzId))
                .onItem().transform(count -> count > 0);
    }

    public Uni<Boolean> existsByCode(String code) {
        return Uni.createFrom().item(() -> count("code", code) > 0).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }
}
