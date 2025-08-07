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
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class EndQuestionTime implements MessageAction {
    
    @Inject GameService gameService;
    @Inject WebSocketHelper webSocketHelper;
    @Inject GameBroadcastAction gameBroadcastAction;
    @Inject GameWebsocket gameWebsocket;

    private static final Logger log = LoggerFactory.getLogger(EndQuestionTime.class);

    @Override
    public WebsocketType type() {
        return WebsocketType.END_QUESTION_TIME;
    }

    @Override
    public void handle(WebSocketConnection connection, JsonObject payload) {
        log.debug("[Flashquizz::EndQuestionTime] Received end question time request from connection: {}", connection.id());
        try {
          Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));
          WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(connection.pathParam(Field.CODE));

          if (game.getStatus().name() != GameStatus.ANSWER_SELECTION.name()) {
            webSocketHelper.sendError(connection, "Game is not in answer selection status");
            return;
          }

          if (authorConnection.id() != connection.id()) {
            webSocketHelper.sendError(connection, "Only the game author can start the game");
            return;
          }

          gameBroadcastAction.broadcastAllChoices(connection);

          gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RESULTS);

          gameBroadcastAction.broadcastGameState(connection);
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                EndQuestionTime.class.getName(),
                "endQuestionTime",
                "Failed to end question time",
                e,
                new WebApplicationException("Failed to end question time", 500));
            webSocketHelper.sendError(connection, e, "Failed to handle end question time request");
        }
    }
}