package fr.cgi.learninghub.flashquizz.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Avatar;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;

@ApplicationScoped
public class RankingService {

  @Inject
  GameUserService gameUserService;
  @Inject
  GameResponseService gameResponseService;
  @Inject
  GameService gameService;

  public JsonArrayBuilder buildAllRanksPayload(String code, Game game) {
    GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
    if (currentQuestion == null) {
      return Json.createArrayBuilder();
    }
    List<GameUser> users = gameUserService.getGameUsersByGameCode(code);
    List<GameResponse> responses = gameResponseService.getResponses(currentQuestion);
    return buildAllRanksPayload(game, users, responses);
  }

  public JsonArrayBuilder buildAllRanksPayload(Game game, List<GameUser> users, List<GameResponse> responses) {
    HashMap<Long, Integer> roundPoints = new HashMap<>();
    HashMap<Long, Instant> responseTime = new HashMap<>();
    for (GameResponse response : responses) {
      Long gameUserId = response.getGameUser().getId();
      roundPoints.merge(gameUserId, response.getPoints() == null ? 0 : response.getPoints(), Integer::sum);
      Instant t = response.getResponseTime();
      responseTime.merge(gameUserId, t, (a, b) -> a.isBefore(b) ? a : b);
    }

    HashMap<Long, Integer> currentScores = new HashMap<>();
    HashMap<Long, Integer> prevScores = new HashMap<>();

    GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
    boolean isFirstRanking = currentQuestion != null && currentQuestion.getOrderNum() == 1;

    for (GameUser user : users) {
      int total = user.getPoints() == null ? 0 : user.getPoints().intValue();
      int gained = roundPoints.getOrDefault(user.getId(), 0);
      currentScores.put(user.getId(), total);

      if (isFirstRanking) {
        prevScores.put(user.getId(), 0);
      } else {
        prevScores.put(user.getId(), total - gained);
      }
    }

    Comparator<GameUser> byCurrent = Comparator
        .<GameUser>comparingInt(gameUser -> currentScores.getOrDefault(gameUser.getId(), 0)).reversed()
        .thenComparing(gameUser -> responseTime.get(gameUser.getId()), Comparator.nullsLast(Comparator.naturalOrder()))
        .thenComparing(GameUser::getId);
    Comparator<GameUser> byPrev = Comparator
        .<GameUser>comparingInt(gameUser -> prevScores.getOrDefault(gameUser.getId(), 0)).reversed()
        .thenComparing(GameUser::getId);

    List<GameUser> orderedCurrent = new ArrayList<>(users);
    orderedCurrent.sort(byCurrent);
    List<GameUser> orderedPrev = new ArrayList<>(users);
    orderedPrev.sort(byPrev);

    Map<Long, Integer> currentPos = toPositions(orderedCurrent);
    Map<Long, Integer> prevPos = toPositions(orderedPrev);

    int winnersLimit = resolveWinnersLimit(game);
    int size = Math.min(winnersLimit, orderedCurrent.size());
    List<GameUser> winnersOnly = orderedCurrent.subList(0, size);

    JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();
    for (GameUser user : winnersOnly) {
      JsonObjectBuilder ob = Json.createObjectBuilder()
          .add(Field.ID, String.valueOf(user.getId()))
          .add(Field.USERNAME, user.getUsername())
          .add(Field.CURRENT_SCORE, currentScores.get(user.getId()))
          .add(Field.PREV_POSITION, prevPos.get(user.getId()))
          .add(Field.CURRENT_POSITION, currentPos.get(user.getId()));
      
      if (user.getColor() != null) {
        ob.add(Field.COLOR, user.getColor());
      }
      
      Avatar avatar = user.getAvatar();
      if (avatar != null) {
        ob.add(Field.AVATAR_EYES, avatar.getEyes());
        ob.add(Field.AVATAR_MOUTH, avatar.getMouth());
      }
      
      arrayBuilder.add(ob);
    }
    return arrayBuilder;
  }

  private static Map<Long, Integer> toPositions(List<GameUser> ordered) {
    return IntStream.range(0, ordered.size())
        .boxed()
        .collect(Collectors.toMap(
            i -> ordered.get(i).getId(),
            i -> i + 1));
  }

  private int resolveWinnersLimit(Game game) {
    NbOfWinnersDisplayed winnersDisplayed = game.getQuizz().getNbOfWinnersDisplayed();
    if (winnersDisplayed == null)
      winnersDisplayed = NbOfWinnersDisplayed.ALL;
    return switch (winnersDisplayed) {
      case THREE -> 3;
      case FIVE -> 5;
      case TEN -> 10;
      case ALL -> Integer.MAX_VALUE;
    };
  }
}