package fr.cgi.learninghub.flashquizz.websockets.actions;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;


@ApplicationScoped
public class GameBroadcastAction {

    @Inject
    GameUserService gameUserService;

    @Inject
    GameService gameService;

    @Inject
    GameWebsocket gameWebsocket;

    @Inject
    WebSocketHelper webSocketHelper;

    // broadcast all informations about the game to author & all connected users
    public void broadcastGameState(WebSocketConnection connection) {
        Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));
        WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(connection.pathParam(Field.CODE));

        String updateMembersMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.MEMBERS_SIZE.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.MEMBERS, gameWebsocket.getConnectionsForCode(connection.pathParam(Field.CODE)).size() > 0 ? 
                    gameWebsocket.getConnectionsForCode(connection.pathParam(Field.CODE)).size() - 1 : 0)
            )
            .build()
            .toString();

        webSocketHelper.sendMessage(authorConnection, updateMembersMessage);

        String statusMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.STATUS.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.STATUS, game.getStatus().name())
            )
            .build()
            .toString();

        webSocketHelper.sendBroadcastMessage(connection, statusMessage);

        String currentQuestionMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.CURRENT_QUESTION.name())
            .add(Field.PAYLOAD, gameService.getCurrentQuestion(game).toJsonObjectBuilder())
            .build()
            .toString();

        webSocketHelper.sendBroadcastMessage(connection, currentQuestionMessage);
    }
}
