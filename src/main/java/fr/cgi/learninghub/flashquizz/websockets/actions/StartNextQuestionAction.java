package fr.cgi.learninghub.flashquizz.websockets.actions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartNextQuestionAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StartNextQuestionAction.class);

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameService gameService;

  @Inject
  GameWebsocket gameWebsocket;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  StartCountdownTimerAction startCountdownTimerAction;

  @Override
  public WebsocketType type() { return WebsocketType.NEXT_QUESTION; }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartNextQuestionAction] Received start next question from connection: {}", connection.id());
    try {
      String code = connection.pathParam(Field.CODE);
      Game game = gameService.getWebsocketGameByCode(code);
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the next question time"); return;
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.BEFORE_QUESTION);
      Boolean isLastQuestion = gameService.isLastQuestion(game);
      if (isLastQuestion) {
        gameService.updateWebsocketGameStatus(game, GameStatus.QUIZ_ENDED);
        gameBroadcastAction.broadcastGameState(connection);
      } else {
        gameService.nextQuestion(game);
        gameBroadcastAction.broadcastGameState(connection);

        Thread.sleep(5000);

        startCountdownTimerAction.startCountdownTimer(connection);
      }
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartNextQuestionAction.class.getName(),
          "handle",
          "Failed to start next question action",
          e,
          new WebApplicationException("Failed to start next question action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start next question request");
    }
  }
}
