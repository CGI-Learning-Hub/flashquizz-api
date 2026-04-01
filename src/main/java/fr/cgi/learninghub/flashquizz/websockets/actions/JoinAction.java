package fr.cgi.learninghub.flashquizz.websockets.actions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameUser.CreateGameUserRequest;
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
public class JoinAction implements MessageAction {

    @Inject
    GameService gameService;
    @Inject
    GameUserService gameUserService;
    @Inject
    WebSocketHelper webSocketHelper;
    @Inject
    GameBroadcastAction gameBroadcastAction;
    @Inject
    GameWebsocket gameWebsocket;

    private static final Logger log = LoggerFactory.getLogger(JoinAction.class);

    @Override
    public WebsocketType type() {
        return WebsocketType.JOIN;
    }

    @Override
    public void handle(WebSocketConnection connection, JsonObject payload) {
        log.debug("[Flashquizz::JoinAction] Received join request from connection: {}", connection.id());
        String username = payload.getString(Field.USERNAME);
        String color = payload.getString(Field.COLOR, null);
        Long id = payload.containsKey(Field.ID) && !payload.isNull(Field.ID)
            ? payload.getJsonNumber(Field.ID).longValue()
            : null;
        String externalId = payload.getString(Field.EXTERNAL_ID, null);

        Short avatarEyes = payload.containsKey(Field.AVATAR_EYES) ? (short) payload.getInt(Field.AVATAR_EYES) : null;
        Short avatarMouth = payload.containsKey(Field.AVATAR_MOUTH) ? (short) payload.getInt(Field.AVATAR_MOUTH) : null;

        String code = connection.pathParam(Field.CODE);

        try {
            Game game = gameService.getWebsocketGameByCode(code);

            if (game == null) {
                webSocketHelper.sendError(connection, "Game not found for code: " + code);
                return;
            }

            if (!game.getAuthorId().equals(externalId)) {

                GameUser gameUser;

                GameUser existingUser = gameUserService.getGameUserById(id, code);
                if (existingUser != null) {
                    gameUser = existingUser;

                    String message = Json.createObjectBuilder()
                            .add(Field.TYPE, WebsocketType.JOIN.name())
                            .add(Field.PAYLOAD, gameUser.toJsonObjectBuilder())
                            .build()
                            .toString();

                    gameWebsocket.registerUser(connection, gameUser.getId());
                    webSocketHelper.sendMessage(connection, message);
                    gameBroadcastAction.broadcastGameState(connection, false);
                    gameBroadcastAction.broadcastPlayerReconnected(connection, gameUser, game);
                } else {
                    CreateGameUserRequest request = new CreateGameUserRequest()
                            .setUsername(username)
                            .setColor(color)
                            .setExternalId(externalId)
                            .setAvatarEyes(avatarEyes)
                            .setAvatarMouth(avatarMouth);

                    gameUser = gameUserService.createGameUser(game, request);

                    if (gameUser == null) {
                        webSocketHelper.sendError(connection, "Failed to create game user");
                        return;
                    }

                    String message = Json.createObjectBuilder()
                            .add(Field.TYPE, WebsocketType.JOIN.name())
                            .add(Field.PAYLOAD, gameUser.toJsonObjectBuilder())
                            .build()
                            .toString();

                    gameWebsocket.registerUser(connection, gameUser.getId());
                    webSocketHelper.sendMessage(connection, message);
                    gameBroadcastAction.broadcastGameStateByCode(code);
                }

            } else {
                gameBroadcastAction.broadcastAuthorReconnected(connection, game);
                gameBroadcastAction.broadcastGameStateByCode(code);
            }
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                    JoinAction.class.getName(),
                    "join",
                    "Failed to join game",
                    e,
                    new WebApplicationException("Failed to join game", 500));
            webSocketHelper.sendError(connection, e, "Failed to handle join request");
        }
    }
}