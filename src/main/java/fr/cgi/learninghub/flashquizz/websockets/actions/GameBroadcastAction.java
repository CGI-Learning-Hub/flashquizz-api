package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameQuestion.GameQuestionWebsocketResponse;
import fr.cgi.learninghub.flashquizz.service.GameQuestionService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;


@ApplicationScoped
public class GameBroadcastAction {

    @Inject
    GameUserService gameUserService;

    @Inject
    GameQuestionService gameQuestionService;

    @Inject
    GameService gameService;

    @Inject
    GameWebsocket gameWebsocket;

    @Inject
    WebSocketHelper webSocketHelper;

    private static final Logger log = LoggerFactory.getLogger(GameBroadcastAction.class);

    public void broadcastGameState(WebSocketConnection connection) {
        broadcastGameState(connection, true);
    }

    // broadcast all informations about the game to author & all connected users
    public void broadcastGameState(WebSocketConnection connection, boolean broadcastPublic) {
        log.debug("[Flashquizz::GameBroadcastAction] Broadcasting game state for connection: {}", connection.id());

        Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

        String updateMembersMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.MEMBERS_SIZE.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.MEMBERS, gameWebsocket.getConnectionsForCode(connection.pathParam(Field.CODE)).size() > 0 ? 
                    gameWebsocket.getConnectionsForCode(connection.pathParam(Field.CODE)).size() - 1 : 0)
            )
            .build()
            .toString();

        webSocketHelper.sendMessageToAuthor(connection, updateMembersMessage);

        String maxQuestionMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.MAX_QUESTION.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.MAX_QUESTION, gameService.getMaxQuestion(game))
            )
            .build()
            .toString();

        webSocketHelper.sendMessageToAuthor(connection, maxQuestionMessage);

        String statusMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.STATUS.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.STATUS, game.getStatus().name())
            )
            .build()
            .toString();

        String currentQuestionMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.CURRENT_QUESTION.name())
            .add(Field.PAYLOAD, new GameQuestionWebsocketResponse(gameService.getCurrentQuestion(game)).toJsonObjectBuilder())
            .build()
            .toString();

        if (broadcastPublic) {
            webSocketHelper.sendBroadcastMessage(connection, statusMessage);
            webSocketHelper.sendBroadcastMessage(connection, currentQuestionMessage);
        } else {
            webSocketHelper.sendMessage(connection, statusMessage);
            webSocketHelper.sendMessage(connection, currentQuestionMessage);
        }
    }

    public void broadcastAllChoices(WebSocketConnection connection) {
        log.debug("[Flashquizz::GameBroadcastAction] Broadcasting all choices for connection: {}", connection.id());

        Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

        GameQuestion currentQuestion = gameService.getCurrentQuestion(game);

        List<Choice> choices = gameQuestionService.getWebsocketChoices(currentQuestion.getId());

        JsonArray choicesArray = Json.createArrayBuilder(
            choices.stream()
            .map(choice -> choice.toJsonObjectBuilder(!currentQuestion.getQuestion().isPoll()).build())
            .toList()
        ).build();

        String choicesMessage = Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.CHOICES_RESULTS.name())
            .add(Field.PAYLOAD, Json.createObjectBuilder()
                .add(Field.CHOICES, choicesArray)
                .build()
            )
            .build()
            .toString();

        webSocketHelper.sendBroadcastMessage(connection, choicesMessage);
    }
}
