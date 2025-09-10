package fr.cgi.learninghub.flashquizz.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.model.gameUser.CreateGameUserRequest;
import fr.cgi.learninghub.flashquizz.repository.GameUserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class GameUserService {

    @Inject
    GameUserRepository gameUserRepository;

    private static final Logger log = LoggerFactory.getLogger(GameUserService.class);

    public GameUser createGameUser(Game game, CreateGameUserRequest createGameUserRequest) {
        GameUser gameUser = new GameUser(game, createGameUserRequest);

        try {
            return gameUserRepository.createGameUser(gameUser);
        } catch (Exception e) {
			log.error("[GameUserService::createGameUser] Failed to create game user: " + e);
			throw new RuntimeException("Failed to create game user");
        }
    }

    public GameUser getGameUserById(String id, String code) {
        return gameUserRepository.findUserInGame(id, code);
    }

    public GameUser getById(Long id) {
        return gameUserRepository.getById(id);
    }

    public List<GameUser> getGameUsersByGameCode(String code) {
        return gameUserRepository.getAllGameUsersByGameCode(code);
    }

    public void addPoints(GameUser user, Integer points) {
        gameUserRepository.addPoints(user, points);
    }

    public void leaveGame(Game game, GameUser gameUser) {
        gameUserRepository.leaveGame(game, gameUser);
    }
}
