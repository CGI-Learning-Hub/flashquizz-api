package fr.cgi.learninghub.flashquizz.repository;

import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.GameUser;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GameUserRepository implements PanacheRepository<GameUser> {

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
        return find("game.code", code).list();
    }
}
