package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class LeaveAction implements MessageAction {

  private static final Logger log = LoggerFactory.getLogger(LeaveAction.class);

  @Inject
  GameService gameService;

  @Inject
  GameWebsocket gameWebsocket;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameUserService gameUserService;

  @Override
  public WebsocketType type() {
    return WebsocketType.LEAVE;
  }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::LeaveAction] Received leave request from connection: {}", connection.id());
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(connection.pathParam(Field.CODE));

      if (authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only players can leave the game");
        return;
      }

      Long userId = gameWebsocket.getUserIdFor(connection);
      if (userId == null) {
        webSocketHelper.sendError(connection, "Unknown user");
        return;
      }
      GameUser user = gameUserService.getById(userId);

      gameUserService.leaveGame(game, user);

      webSocketHelper.sendMessage(connection, Json.createObjectBuilder()
          .add(Field.TYPE, WebsocketType.LEAVE.name())
          .add(Field.PAYLOAD, Json.createObjectBuilder())
          .build()
          .toString());

      List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(connection.pathParam(Field.CODE));

      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
        .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
        .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, gameUsers.size()))
        .build()
        .toString());
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartResultAction.class.getName(),
          "handle",
          "Failed to leave action",
          e,
          new WebApplicationException("Failed to leave action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle leave request");
    }

  }
}
