package fr.cgi.learninghub.flashquizz.repository;

import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GameUserRepository implements PanacheRepository<GameUser> {

    @Inject
    EntityManager entityManager;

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
