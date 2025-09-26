package fr.cgi.learninghub.flashquizz.repository;

import java.util.Date;
import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.infrastructure.Infrastructure;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GameUserRepository implements PanacheRepository<GameUser> {

    @Inject
    EntityManager entityManager;

    public Uni<Long> countAllUsers(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "SELECT COUNT(gu) FROM GameUser gu WHERE 1=1";

            if (start != null) {
                query += " AND gu.creationDate >= :start";
            }

            if (end != null) {
                query += " AND gu.creationDate < :end";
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

    public Uni<Long> countUsersResponded(Date start, Date end) {
        return Uni.createFrom().item(() -> {
            String query = "SELECT COUNT(DISTINCT gu.id) " +
                    "FROM GameUser gu JOIN gu.responses r " +
                    "WHERE 1=1";

            if (start != null) {
                query += " AND gu.creationDate >= :start";
            }

            if (end != null) {
                query += " AND gu.creationDate < :end";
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

    public GameUser createGameUser(GameUser gameUser) {
        persistAndFlush(gameUser);
        return gameUser;
    }

    public GameUser findUserInGame(String id, String code) {
        return find("id = ?1 and game.code = ?2", id, code).firstResult();
    }

    public GameUser getById(Long id) {
        return findById(id);
    }

    public List<GameUser> getAllGameUsersByGameCode(String code) {
        return find("game.code = ?1 and isActive = true", code).list();
    }

    public int addPoints(GameUser user, Integer points) {
        int delta = (points == null) ? 0 : points;
        if (delta == 0) return 0;

        return getEntityManager()
            .createQuery(
                "update GameUser gu " +
                "set gu.points = coalesce(gu.points, 0) + :delta " +
                "where gu.id = :id"
            )
            .setParameter("delta", delta)
            .setParameter("id", user.getId())
            .executeUpdate();
    }

    public void leaveGame(Game game, GameUser gameUser) {
        update("isActive = ?1 WHERE game.id = ?2 AND id = ?3", false, game.getId(), gameUser.getId());
        entityManager.flush();
        entityManager.clear();
    }
}
