package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartQuestionTimerAction {

  @Inject
  GameService gameService;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameUserService gameUserService;

  @Inject
  StartQuestionDisplay startQuestionDisplay;

  private static final Logger log = LoggerFactory.getLogger(StartQuestionTimerAction.class);

  public void startQuestionDisplayTimer(WebSocketConnection connection) {
    log.debug("[Flashquizz::StartQuestionTimerAction] Start question display timer from connection: {}", connection.id());
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

      gameService.updateWebsocketGameStatus(game, GameStatus.QUESTION_DISPLAY);

      List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(connection.pathParam(Field.CODE));

      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
          .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
          .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, gameUsers.size()))
          .build()
          .toString());

      gameBroadcastAction.broadcastGameState(connection);

      Thread.sleep(5000);

      startQuestionDisplay.startQuestionDisplay(connection);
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
