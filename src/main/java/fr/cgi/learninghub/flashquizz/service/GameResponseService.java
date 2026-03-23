package fr.cgi.learninghub.flashquizz.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.repository.GameResponseRepository;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.gameResponse.ChoiceCountResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class GameResponseService {

  @Inject
  GameResponseRepository gameResponseRepository;

  private static final Logger log = LoggerFactory.getLogger(GameResponseService.class);

  private static final double ELAPSED_TIME_MAX_POINTS = 0.5;
  private static final int MAX_POINTS_PER_CORRECT_QCM = 500;
  private static final int MAX_POINTS_UNIQUE_QUESTION = 1000;
  private static final long MAX_TIME = 60_000L;

  public GameResponse createGameResponse(GameQuestion gameQuestion, GameUser gameUser, List<Choice> choices, Integer points, Instant responseTime) {
    try {
      GameResponse gameResponse = new GameResponse(gameQuestion, gameUser, choices, points, responseTime);
      GameResponse saved = gameResponseRepository.createGameResponse(gameResponse);
      return saved;
    } catch (Exception e) {
      log.error("[GameResponseService::createGameResponse] Failed to create game response", e);
      throw new RuntimeException("Failed to create game response", e);
    }
  }

  public GameResponse createWordCloudResponse(GameQuestion gameQuestion, GameUser gameUser, String word, Instant responseTime) {
    try {
      GameResponse gameResponse = new GameResponse(gameQuestion, gameUser, List.of(), 0, responseTime);
      gameResponse.setWordCloudAnswer(word);
      GameResponse saved = gameResponseRepository.createGameResponse(gameResponse);
      return saved;
    } catch (Exception e) {
      log.error("[GameResponseService::createWordCloudResponse] Failed to create word cloud response", e);
      throw new RuntimeException("Failed to create word cloud response", e);
    }
  }

  public Map<String, Long> getWordCloudAnswers(GameQuestion gameQuestion) {
    return getResponses(gameQuestion).stream()
            .filter(r -> r.getWordCloudAnswer() != null)
            .collect(Collectors.groupingBy(GameResponse::getWordCloudAnswer, Collectors.counting()));
  }

  public List<GameResponse> getResponses(GameQuestion gameQuestion) {
    Long gqId = gameQuestion != null ? gameQuestion.getId() : null;
    List<GameResponse> list = gameResponseRepository.getResponses(gqId);
    return list;
  }

  public List<GameResponse> getResponsesByGameQuestionId(Long gameQuestionId) {
    if (gameQuestionId == null) {
      return List.of();
    }
    return gameResponseRepository.getResponses(gameQuestionId);
  }

  public GameResponse getResponseByUserId(GameQuestion gameQuestion, GameUser user) {
    if (gameQuestion == null || user == null) {
        return null;
    }
    Long gameQuestionId = gameQuestion.getId();
    Long userId = user.getId();
    return gameResponseRepository.getResponseByUserId(gameQuestionId, userId);
  }

  public List<ChoiceCountResponse> getResponsesWithCount(List<Choice> choices, List<GameResponse> gameResponses) {
    Map<Long, Long> countByChoiceId = gameResponses.stream()
      .flatMap(r -> r.getChoices().stream())
      .collect(Collectors.groupingBy(Choice::getId, Collectors.counting()));

    return choices.stream()
      .map(c -> new ChoiceCountResponse(
          c,
          countByChoiceId.getOrDefault(c.getId(), 0L).intValue()
      ))
      .collect(Collectors.toList());
  }

  public List<GameResponse> getResponsesByUser(GameQuestion gameQuestion, GameUser user) {
    return gameResponseRepository.find("gameQuestion = ?1 and gameUser = ?2", gameQuestion, user).list();
  }

  public Integer calculatePoints(List<Choice> choices, GameQuestion gameQuestion, Instant responseTime) {
    QuestionType type = gameQuestion != null && gameQuestion.getQuestion() != null ? gameQuestion.getQuestion().getType() : null;

    if (type == null) {
      return 0;
    }

    switch (type) {
      case MULTIPLE: {
        return this.calculateMultipleChoicePoints(choices, gameQuestion, responseTime);
      }
      case UNIQUE:
      case BOOLEAN: {
        return this.calculateUniqueAndBooleanChoicePoints(choices, gameQuestion, responseTime);
      }
      default:
        return 0;
    }
  }

  private Integer calculateMultipleChoicePoints(List<Choice> choices, GameQuestion gameQuestion, Instant responseTime) {
    if (choices == null || choices.isEmpty()) {
      return 0;
    }

    long availableMs = resolveAvailableTimeMs(gameQuestion);
    double tf = computeTimeFactor(gameQuestion.getBeginDate(), responseTime, availableMs);
    int pointsPerCorrect = (int) Math.round(MAX_POINTS_PER_CORRECT_QCM * tf);
    int penaltyPerWrong  = (int) Math.round(pointsPerCorrect / 2.0);

    int correct = (int) choices.stream()
      .filter(c -> Boolean.TRUE.equals(c.isCorrect()))
      .count();

    int wrong = choices.size() - correct;

    int total = correct * pointsPerCorrect - wrong * penaltyPerWrong;
    int clamped = Math.max(0, total);

    return clamped;
  }

  private Integer calculateUniqueAndBooleanChoicePoints(List<Choice> choices, GameQuestion gameQuestion, Instant responseTime) {
    if (choices == null || choices.isEmpty()) {
      return 0;
    }

    Choice selectedChoice = choices.get(0);

    if (!selectedChoice.isCorrect()) {
      return 0;
    }

    int maxPoints = MAX_POINTS_UNIQUE_QUESTION;
    long availableMs = resolveAvailableTimeMs(gameQuestion);
    double tf = computeTimeFactor(gameQuestion.getBeginDate(), responseTime, availableMs);
    int result = (int) Math.round(maxPoints * tf);
    return result;
  }

  private double computeTimeFactor(Instant beginDate, Instant responseTime, long availableMs) {
    long elapsedMs = Math.max(0, Duration.between(beginDate, responseTime).toMillis());

    // ≤ 0.5s = max points
    if (elapsedMs <= ELAPSED_TIME_MAX_POINTS) {
      return 1.0;
    }

    if (availableMs <= 0) {
      return 0.5;
    }

    double ratio = Math.min(1.0, (double) elapsedMs / (double) availableMs);
    double factor = 1.0 - (ratio * 0.5);
    if (factor < 0.0) factor = 0.0;
    if (factor > 1.0) factor = 1.0;

    return factor;
  }

  private long resolveAvailableTimeMs(GameQuestion gameQuestion) {
    Long d = null;
    try {
      d = gameQuestion.getQuestion().getTime();
    } catch (Exception ignored) {}
    long result = (d != null && d > 0) ? d * 1000 : MAX_TIME;
    return result;
  }
}
