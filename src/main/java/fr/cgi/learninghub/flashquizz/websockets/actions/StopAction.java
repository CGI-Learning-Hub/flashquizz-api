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
import fr.cgi.learninghub.flashquizz.service.RankingService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StopAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StopAction.class);

  @Inject WebSocketHelper webSocketHelper;
  @Inject GameService gameService;
  @Inject GameWebsocket gameWebsocket;
  @Inject GameBroadcastAction gameBroadcastAction;
  @Inject RankingService rankingService;

  @Override
  public WebsocketType type() { return WebsocketType.STOP; }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StopAction] Received stop request from connection: {}", connection.id());
    try {
      String code = connection.pathParam(Field.CODE);
      Game game = gameService.getWebsocketGameByCode(code);

      String query = connection.handshakeRequest().query();
      String externalId = webSocketHelper.extractQueryParam(query, Field.EXTERNAL_ID);

      if (externalId == null || !game.getAuthorId().equals(externalId)) {
        webSocketHelper.sendError(connection, "Only the game author can stop the game");
        return;
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.STOPPED);

      gameService.stopGame(game);

      gameBroadcastAction.broadcastGameState(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
        StopAction.class.getName(), "handle", "Failed to stop action", e,
        new WebApplicationException("Failed to stop action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle stop action");
    }
  }
}