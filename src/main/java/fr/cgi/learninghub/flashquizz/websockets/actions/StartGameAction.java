package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.concurrent.Callable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.GameConfig;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameTimerService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import io.vertx.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartGameAction implements MessageAction {

  @Inject
  GameTimerService gameTimerService;

  @Inject
  Vertx vertx;

  @Inject
  GameService gameService;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameWebsocket gameWebsocket;

  @Inject
  GameConfig gameConfig;

  private static final Logger log = LoggerFactory.getLogger(StartGameAction.class);

  @Override
  public WebsocketType type() {
    return WebsocketType.START_QUIZ;
  }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartGameAction] Received start game request from connection: {}", connection.id());
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(connection.pathParam(Field.CODE));

      if (game.getStatus() != GameStatus.WAITING) {
        webSocketHelper.sendError(connection, "Game is not in waiting status");
        return;
      }

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the game");
        return;
      }

      gameService.startGame(game);

      GameQuestion currentQuestion = gameService.getCurrentQuestion(game);

      boolean isPresentation = currentQuestion != null &&
          currentQuestion.getQuestion().getType() == QuestionType.PRESENTATION;

      if (isPresentation) {
        gameService.updateWebsocketGameStatus(game, GameStatus.QUESTION_DISPLAY);
        gameBroadcastAction.broadcastGameState(connection);
      } else {
        gameService.updateWebsocketGameStatus(game, GameStatus.BEFORE_QUESTION);
        gameBroadcastAction.broadcastGameState(connection);

        vertx.setTimer(gameConfig.getTransitionTime(), id -> {
          String code = connection.pathParam(Field.CODE);
          vertx.executeBlocking((Callable<Void>) () -> {
            try {
              gameTimerService.startCountdown(code);
              return null;
            } catch (Throwable t) {
              throw t;
            }
          });
        });
      }
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartGameAction.class.getName(),
          "startGame",
          "Failed to start game",
          e,
          new WebApplicationException("Failed to start game", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start game request");
    }
  }
}