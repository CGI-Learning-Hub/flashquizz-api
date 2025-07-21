package fr.cgi.learninghub.flashquizz.websockets.handlers;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameUser.CreateGameUserRequest;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class JoinHandler implements MessageHandler {

    private static final Logger log = LoggerFactory.getLogger(JoinHandler.class);
    
    @Inject GameService gameService;
    @Inject GameUserService gameUserService;
    @Inject WebSocketHelper webSocketHelper;

    @Override
    public WebsocketType type() {
        return WebsocketType.JOIN;
    }

    @Override
    public void handle(WebSocketConnection connection, JsonObject payload) {
        String username = payload.getString(Field.USERNAME);
        String color = payload.getString(Field.COLOR, null);
        String id = payload.getString(Field.ID, null);
        String externalId = payload.getString(Field.EXTERNAL_ID, null);
        String code = connection.pathParam(Field.CODE);

        try {
            Game game = gameService.getWebsocketGameByCode(code);

            if (game == null) {
                webSocketHelper.sendError(connection, "Game not found for code: " + code);
                return;
            }

            if (game.getAuthorId().equals(externalId)) {
                webSocketHelper.sendError(connection, "You cannot join your own game as a player. Use the admin interface instead.");
                return;
            }

            GameUser gameUser;
            
            // check if user already exists
            GameUser existingUser = gameUserService.getGameUserById(id, code);
            if (existingUser != null) {
                gameUser = existingUser;
            } else {
                // create new user if not found
                CreateGameUserRequest request = new CreateGameUserRequest()
                        .setUsername(username)
                        .setColor(color)
                        .setExternalId(externalId);

                gameUser = gameUserService.createGameUser(game, request);

                if (gameUser == null) {
                    webSocketHelper.sendError(connection, "Failed to create game user");
                    return;
                }
            }

            JsonObjectBuilder payloadBuilder = Json.createObjectBuilder()
                .add(Field.USERNAME, gameUser.getUsername())
                .add(Field.ID, gameUser.getId());

            if (gameUser.getColor() != null) {
                payloadBuilder.add(Field.COLOR, gameUser.getColor());
            }

            String message = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.JOIN.name())
                .add(Field.PAYLOAD, payloadBuilder)
                .build()
                .toString();

            JsonArrayBuilder membersArray = Json.createArrayBuilder();
            List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(code);
            
            for (GameUser user : gameUsers) {
                JsonObjectBuilder memberBuilder = Json.createObjectBuilder()
                    .add(Field.ID, user.getId())
                    .add(Field.USERNAME, user.getUsername())
                    .add(Field.POINTS, user.getPoints() != null ? user.getPoints() : 0L);

                if (user.getColor() != null) {
                    memberBuilder.add(Field.COLOR, user.getColor());
                }
                
                if (user.getExternalId() != null) {
                    memberBuilder.add(Field.EXTERNAL_ID, user.getExternalId());
                }
                
                membersArray.add(memberBuilder);
            }

            String updateMembersMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.MEMBERS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder()
                    .add(Field.MEMBERS, membersArray)
                )
                .build()
                .toString();

            webSocketHelper.sendMessage(connection, message);

            webSocketHelper.sendBroadcastMessage(connection, updateMembersMessage);
        } catch (Exception e) {
            log.error("Failed to handle join request: " + e.toString());
            webSocketHelper.sendError(connection, e, "Failed to handle join request");
        }
    }
}