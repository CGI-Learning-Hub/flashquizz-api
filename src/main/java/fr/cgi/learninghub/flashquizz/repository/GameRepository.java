package fr.cgi.learninghub.flashquizz.repository;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.model.game.UpdateGameRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;

@ApplicationScoped
@Transactional
public class GameRepository implements PanacheRepository<Game> {

    @Inject
    EntityManager entityManager;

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
        return Uni.createFrom().item(() -> find(Field.CODE, code).firstResultOptional())
                .map(optional -> optional.orElse(null))
                .runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<List<Game>> findByQuizzId(Long quizzId) {
        return Uni.createFrom().item(() ->
                list("quizz.id", quizzId)
        ).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Game> getGameActiveByQuizzId(Long quizzId) {
        return Uni.createFrom().item(() ->
                find("quizz.id = ?1 and finishedDate is null", quizzId).firstResultOptional()
        ).map(optional -> optional.orElse(null)).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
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
        return Uni.createFrom().item(() -> count(Field.CODE, code) > 0).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countAllGames(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "SELECT COUNT(g) FROM Game g WHERE 1=1";

            if (start != null) {
                query += " AND g.createdDate >= :start";
            }

            if (end != null) {
                query += " AND g.createdDate < :end";
            }

            TypedQuery<Long> typedQuery = entityManager.createQuery(query, Long.class);

            if (start != null) {
                typedQuery.setParameter("start", start);
            }

            if (end != null) {
                typedQuery.setParameter("end", end);
            }

            return typedQuery.getSingleResult();
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Uni<Long> countGamesWithAtLeastOneUser(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "SELECT COUNT(DISTINCT g.id) FROM Game g JOIN g.gameUsers u WHERE 1=1";

            if (start != null) {
                query += " AND g.createdDate >= :start";
            }

            if (end != null) {
                query += " AND g.createdDate < :end";
            }

            TypedQuery<Long> typedQuery = entityManager.createQuery(query, Long.class);

            if (start != null) {
                typedQuery.setParameter("start", start);
            }

            if (end != null) {
                typedQuery.setParameter("end", end);
            }

            return typedQuery.getSingleResult();
        }).runSubscriptionOn(Infrastructure.getDefaultWorkerPool());
    }

    public Game getWebsocketGameByCode(String code) {
        return find(Field.CODE, code).firstResultOptional().orElse(null);
    }

    public void updateWebsocketGameStatus(String code, GameStatus status) {
        update("status = ?1 where code = ?2", status, code);
        entityManager.flush();
        entityManager.clear();
    }

    public void updateQuestionOrder(String code, Long questionOrder) {
        update("questionOrder = ?1 where code = ?2", questionOrder, code);
        entityManager.flush();
        entityManager.clear();
    }

    public Long getMaxQuestion(Game game) {
        if (game == null || game.getQuizz() == null) {
            return 0L;
        }
        return entityManager.createQuery(
            "SELECT COUNT(q) FROM Question q WHERE q.quizz.id = :quizzId AND q.deletedAt IS NULL", Long.class
        )
        .setParameter("quizzId", game.getQuizz().getId())
        .getSingleResult();
    }

    public void startGame(String code) {
        update("startedDate = ?1, finishedDate = null WHERE code = ?2 AND startedDate IS NULL", new Date(), code);
        entityManager.flush();
        entityManager.clear();
    }

    public void stopGame(String code) {
        update("finishedDate = ?1 WHERE code = ?2 AND finishedDate IS NULL", new Date(), code);
        entityManager.flush();
        entityManager.clear();
    }
}
