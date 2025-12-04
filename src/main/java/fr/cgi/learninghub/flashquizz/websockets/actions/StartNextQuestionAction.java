package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.concurrent.Callable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.GameConfig;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameTimerService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import io.vertx.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartNextQuestionAction implements MessageAction {
  private static final Logger log = LoggerFactory.getLogger(StartNextQuestionAction.class);

  @Inject
  Vertx vertx;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameService gameService;

  @Inject
  GameWebsocket gameWebsocket;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameTimerService gameTimerService;

  @Inject
  GameConfig gameConfig;

  @Override
  public WebsocketType type() {
    return WebsocketType.NEXT_QUESTION;
  }

  @Override
  public void handle(WebSocketConnection connection, JsonObject payload) {
    log.debug("[Flashquizz::StartNextQuestionAction] Received start next question from connection: {}",
        connection.id());
    try {
      String code = connection.pathParam(Field.CODE);
      Game game = gameService.getWebsocketGameByCode(code);
      WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);

      if (!authorConnection.id().equals(connection.id())) {
        webSocketHelper.sendError(connection, "Only the game author can start the next question time");
        return;
      }

      Boolean isLastQuestion = gameService.isLastQuestion(game);
      if (isLastQuestion) {
        gameService.updateWebsocketGameStatus(game, GameStatus.QUIZ_ENDED);
        gameBroadcastAction.broadcastGameState(connection);
        if (authorConnection.id().equals(connection.id())) {
          gameBroadcastAction.broadcastRankingToAuthor(connection, game);
        }
      } else {
        gameService.nextQuestion(game);

        Game updatedGame = gameService.getWebsocketGameByCode(code);
        GameQuestion currentQuestion = gameService.getCurrentQuestion(updatedGame);

        boolean isPresentation = currentQuestion != null &&
            currentQuestion.getQuestion().getType() == QuestionType.PRESENTATION;

        if (isPresentation) {
          gameService.updateWebsocketGameStatus(updatedGame, GameStatus.QUESTION_DISPLAY);
          gameBroadcastAction.broadcastGameState(connection);
        } else {
          gameService.updateWebsocketGameStatus(updatedGame, GameStatus.BEFORE_QUESTION);
          gameBroadcastAction.broadcastGameState(connection);

          vertx.setTimer(gameConfig.getTransitionTime(), id -> {
            vertx.executeBlocking((Callable<Void>) () -> {
              try {
                gameTimerService.startCountdown(code);
                return null;
              } catch (Throwable t) {
                throw t;
              }
            });
          });
        }
      }
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
          StartNextQuestionAction.class.getName(),
          "handle",
          "Failed to start next question action",
          e,
          new WebApplicationException("Failed to start next question action", 500));
      webSocketHelper.sendError(connection, e, "Failed to handle start next question request");
    }
  }
}