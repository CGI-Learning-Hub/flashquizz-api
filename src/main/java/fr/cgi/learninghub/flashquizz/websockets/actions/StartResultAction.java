package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameResponse.ChoiceCountResponse;
import fr.cgi.learninghub.flashquizz.service.GameResponseService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartResultAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StartResultAction.class);

  @Inject
  GameService gameService;

  @Inject
  GameResponseService gameResponseService;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameWebsocket gameWebsocket;

  @Inject
  WebSocketHelper webSocketHelper;

  @Override
  public WebsocketType type() {
    return WebsocketType.START_RESULTS;
  }

  @Transactional
  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartResultAction] Received start result request from connection: {}", connection.id());
    try {
      Game game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(connection.pathParam(Field.CODE));

      if (game.getStatus() != GameStatus.ANSWER_SELECTION) {
        webSocketHelper.sendError(connection, "Game is not in answer selection status");
        return;
      }

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the results time");
        return;
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RESULTS);
      game = gameService.getWebsocketGameByCode(connection.pathParam(Field.CODE));

      GameQuestion currentQuestion = gameService.getCurrentQuestion(game);

      List<Choice> choices = currentQuestion.getQuestion().getChoices();
      List<GameResponse> gameResponses = gameResponseService.getResponses(currentQuestion);

      List<ChoiceCountResponse> choicesCount = gameResponseService.getResponsesWithCount(choices, gameResponses);

      JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();
        choicesCount.forEach(cc -> arrayBuilder.add(
          Json.createObjectBuilder()
            .add(Field.CHOICE, cc.getChoice().toJsonObjectBuilder(true))
            .add(Field.COUNT, cc.getCount())
        ));
      
      webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
        .add(Field.TYPE, WebsocketType.ALL_RESULTS.name())
        .add(Field.PAYLOAD, arrayBuilder)
        .build()
        .toString());

      gameBroadcastAction.broadcastAllChoices(connection);
      gameBroadcastAction.broadcastGameState(connection);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartResultAction.class.getName(),
          "handle",
          "Failed to start result action",
          e,
          new WebApplicationException("Failed to start result action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start result request");
    }
  }
}
