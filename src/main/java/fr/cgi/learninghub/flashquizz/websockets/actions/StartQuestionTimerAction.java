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
public class StartQuestionTimerAction {

  @Inject
  GameService gameService;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  public void startQuestionDisplayTimer(WebSocketConnection connection) {
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

      gameService.updateWebsocketGameStatus(game, GameStatus.QUESTION_DISPLAY);

      gameBroadcastAction.broadcastGameState(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartQuestionTimerAction.class.getName(),
          "startQuestionDisplayTimer",
          "Failed to start question display timer",
          e,
          new WebApplicationException("Failed to start question display timer", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start question display timer request");
    }
  }
  
}
