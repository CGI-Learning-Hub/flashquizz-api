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
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartCountdownTimerAction {

  @Inject
  GameService gameService;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  StartQuestionTimerAction startQuestionTimerAction;

  private static final Logger log = LoggerFactory.getLogger(StartCountdownTimerAction.class);

  public void startCountdownTimer(WebSocketConnection connection) {
    log.debug("[Flashquizz::StartCountdownTimerAction] Start countdown timer from connection: {}", connection.id());
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

      gameService.updateWebsocketGameStatus(game, GameStatus.COUNTDOWN);

      gameBroadcastAction.broadcastGameState(connection);

      // reset allAnswersSize
      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
        .add(Field.TYPE, WebsocketType.ALL_ANSWERS.name())
        .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_ANSWERS_SIZE, 0))
        .build()
        .toString());

      Thread.sleep(3000);

      startQuestionTimerAction.startQuestionDisplayTimer(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartCountdownTimerAction.class.getName(),
          "startCountdownTimer",
          "Failed to start countdown timer",
          e,
          new WebApplicationException("Failed to start countdown timer", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start countdown timer request");
    }
  }
  
}
