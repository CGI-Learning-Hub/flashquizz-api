package fr.cgi.learninghub.flashquizz.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.repository.GameResponseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class GameResponseService {

  @Inject
  GameResponseRepository gameResponseRepository;

  private static final Logger log = LoggerFactory.getLogger(GameUserService.class);

  public GameResponse createGameResponse(GameQuestion gameQuestion, GameUser gameUser, List<Choice> choices) {
    try {
      GameResponse gameResponse = new GameResponse(gameQuestion, gameUser, choices);
      return gameResponseRepository.createGameResponse(gameResponse);
    } catch (Exception e) {
      log.error("[GameResponseService::createGameResponse] Failed to create game response: " + e);
      throw new RuntimeException("Failed to create game response", e);
    }
  }

  public List<GameResponse> getResponses(GameQuestion gameQuestion) {
    return gameResponseRepository.getResponses(gameQuestion.getId());
  }
}
