package fr.cgi.learninghub.flashquizz.websockets.actions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.RankingService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartRankingAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StartRankingAction.class);

  @Inject
  WebSocketHelper webSocketHelper;
  @Inject
  GameService gameService;
  @Inject
  GameWebsocket gameWebsocket;
  @Inject
  GameBroadcastAction gameBroadcastAction;
  @Inject
  RankingService rankingService;

  @Override
  public WebsocketType type() {
    return WebsocketType.START_RANKING;
  }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartRankingAction] Received start ranking request from connection: {}", connection.id());
    try {
      String code = connection.pathParam(Field.CODE);
      Game game = gameService.getWebsocketGameByCode(code);
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the ranking time");
        return;
      }

      GameQuestion currentQuestion = gameService.getCurrentQuestion(game);

      if (game.getStatus() != GameStatus.QUIZ_ENDED) {
        if (currentQuestion == null) {
          webSocketHelper.sendError(connection, "No current question");
          return;
        }

        if (currentQuestion.getQuestion().isPoll() || !currentQuestion.getQuestion().isScoreable()) {
          log.debug("[Flashquizz::StartRankingAction] Current question is not scoreable, skipping ranking display");
          webSocketHelper.sendError(connection, "Current question does not generate points, cannot display ranking");
          return;
        }
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RANKING);

      JsonArrayBuilder arrayBuilder = rankingService.buildAllRanksPayload(code, game);

      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
          .add(Field.TYPE, WebsocketType.ALL_RANKS.name())
          .add(Field.PAYLOAD, arrayBuilder)
          .build()
          .toString());

      gameBroadcastAction.broadcastGameState(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartRankingAction.class.getName(), "handle", "Failed to start ranking action", e,
          new WebApplicationException("Failed to start ranking action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start ranking request");
    }
  }
}