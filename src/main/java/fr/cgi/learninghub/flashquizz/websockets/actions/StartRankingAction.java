package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameQuestionService;
import fr.cgi.learninghub.flashquizz.service.GameResponseService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartRankingAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StartRankingAction.class);

  @Inject WebSocketHelper webSocketHelper;
  @Inject GameService gameService;
  @Inject GameWebsocket gameWebsocket;
  @Inject GameBroadcastAction gameBroadcastAction;
  @Inject GameUserService gameUserService;
  @Inject GameResponseService gameResponseService;
  @Inject GameQuestionService gameQuestionService;

  @Override
  public WebsocketType type() { return WebsocketType.START_RANKING; }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartRankingAction] Received start ranking request from connection: {}", connection.id());
    try {
      String code = connection.pathParam(Field.CODE);
      Game game = gameService.getWebsocketGameByCode(code);
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);

      if (game.getStatus() != GameStatus.DISPLAY_RESULTS) {
        webSocketHelper.sendError(connection, "Game is not in display results status");
        return;
      }

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the ranking time"); return;
      }

      GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
      if (currentQuestion == null) {
        webSocketHelper.sendError(connection, "No current question");
        return;
      }

      // DISPLAY NEXT QUESTION IF DISPLAYS RANKING IF NOT GOOD
      if (game.getQuizz().getDisplayRanking() == DisplayRanking.NEVER) {
        // skip ranking and pass next question
        return;
      } else if (game.getQuizz().getDisplayRanking() == DisplayRanking.END) {
        Boolean isLastQuestion = gameService.isLastQuestion(game);
        if (!isLastQuestion) {
          // next question
          return;
        }
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RANKING);

      List<GameUser> users = gameUserService.getGameUsersByGameCode(code);
      List<GameResponse> responses = gameResponseService.getResponses(currentQuestion);

      HashMap<Long, Integer> roundPoints = new HashMap<Long, Integer>();
      HashMap<Long, Instant> responseTime = new HashMap<Long, Instant>();
      for (GameResponse response : responses) {
        Long uid = response.getGameUser().getId();
        roundPoints.merge(uid, response.getPoints() == null ? 0 : response.getPoints(), Integer::sum);
        Instant time = response.getResponseTime();
        responseTime.merge(uid, time, (a, b) -> a.isBefore(b) ? a : b);
      }

      HashMap<Long, Integer> currentScores = new HashMap<Long, Integer>();
      HashMap<Long, Integer> prevScores    = new HashMap<Long, Integer>();
      for (GameUser user : users) {
        int total  = user.getPoints() == null ? 0 : user.getPoints().intValue();
        int gained = roundPoints.getOrDefault(user.getId(), 0);
        currentScores.put(user.getId(), total);
        prevScores.put(user.getId(), total - gained);
      }

      Comparator<GameUser> byCurrent =
        Comparator.<GameUser>comparingInt(user -> currentScores.getOrDefault(user.getId(), 0)).reversed()
          .thenComparing(user -> responseTime.get(user.getId()), Comparator.nullsLast(Comparator.naturalOrder()))
          .thenComparing(GameUser::getId);

      Comparator<GameUser> byPrev =
        Comparator.<GameUser>comparingInt(u -> prevScores.getOrDefault(u.getId(), 0)).reversed()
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
        JsonObjectBuilder objectBuilder = Json.createObjectBuilder()
          .add(Field.ID, String.valueOf(user.getId()))
          .add(Field.USERNAME, user.getUsername())
          .add(Field.CURRENT_SCORE, currentScores.get(user.getId()))
          .add(Field.PREV_POSITION, prevPos.get(user.getId()))
          .add(Field.CURRENT_POSITION, currentPos.get(user.getId()));
        if (user.getColor() != null) {
          objectBuilder.add(Field.COLOR, user.getColor());
        }
        arrayBuilder.add(objectBuilder);
      }

      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
        .add(Field.TYPE, WebsocketType.ALL_RANKS.name())
        .add(Field.PAYLOAD, arrayBuilder)
        .build()
        .toString()
      );

      gameBroadcastAction.broadcastGameState(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
        StartRankingAction.class.getName(), "handle", "Failed to start ranking action", e,
        new WebApplicationException("Failed to start ranking action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start ranking request");
    }
  }

  private static Map<Long, Integer> toPositions(List<GameUser> ordered) {
    return IntStream.range(0, ordered.size())
      .boxed()
      .collect(Collectors.toMap(
        i -> ordered.get(i).getId(),
        i -> i + 1
      ));
  }

  private int resolveWinnersLimit(Game game) {
    NbOfWinnersDisplayed winnersDisplayed = game.getQuizz().getNbOfWinnersDisplayed();
    if (winnersDisplayed == null) winnersDisplayed = NbOfWinnersDisplayed.ALL;

    switch (winnersDisplayed) {
      case THREE: return 3;
      case FIVE:  return 5;
      case TEN:   return 10;
      case ALL:
      default:    return Integer.MAX_VALUE;
    }
  }
}
