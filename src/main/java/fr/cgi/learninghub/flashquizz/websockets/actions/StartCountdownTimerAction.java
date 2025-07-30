package fr.cgi.learninghub.flashquizz.websockets.actions;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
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

  public void startCountdownTimer(WebSocketConnection connection) {
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

      gameService.updateWebsocketGameStatus(game, GameStatus.COUNTDOWN);

      gameBroadcastAction.broadcastGameState(connection);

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
