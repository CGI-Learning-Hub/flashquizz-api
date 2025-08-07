package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.List;
import java.util.concurrent.TimeUnit;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameQuestionService;
import fr.cgi.learninghub.flashquizz.service.GameResponseService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import io.quarkus.websockets.next.WebSocketConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class StartQuestionDisplay {

    @Inject  
    WebSocketHelper webSocketHelper;

    @Inject  
    GameService gameService;

    @Inject  
    GameQuestionService gameQuestionService;

    @Inject
    GameResponseService gameResponseService;

    @Inject
    GameUserService gameUserService;

    @Inject  
    GameBroadcastAction gameBroadcastAction;

    private static final Logger log = LoggerFactory.getLogger(StartQuestionDisplay.class);

    public void startQuestionDisplay(WebSocketConnection connection) {
        log.debug("[Flashquizz::StartQuestionDisplay] Start question display from connection: {}", connection.id());
        String code = connection.pathParam(Field.CODE);

        try {
            Game game = gameService.getWebsocketGameByCode(code);
            gameService.updateWebsocketGameStatus(game, GameStatus.ANSWER_SELECTION);
            GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
            gameQuestionService.startQuestion(currentQuestion);

            gameBroadcastAction.broadcastGameState(connection);

            List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(code);

            webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, gameUsers.size()))
                .build()
                .toString());

            int duration = currentQuestion.getQuestion().getTime().intValue();
            if (duration > 0) {
                AtomicInteger secondsLeft = new AtomicInteger(duration);

                while (secondsLeft.get() > 0) {
                    int responsesCount = gameResponseService.getResponses(currentQuestion).size();
                    int playersCount   = gameUserService.getGameUsersByGameCode(code).size();
                    if (responsesCount >= playersCount) {
                        log.debug("[Flashquizz::StartQuestionDisplay] All players have answered, stopping timer.");
                        String timeLeftMessage = Json.createObjectBuilder()
                            .add(Field.TYPE, WebsocketType.TIME_LEFT.name())
                            .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.TIME, 0))
                            .build()
                            .toString();
                        webSocketHelper.sendBroadcastMessage(connection, timeLeftMessage);
                        break;
                    }

                    int left = secondsLeft.decrementAndGet();
                    String timeLeftMessage = Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.TIME_LEFT.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                            .add(Field.TIME, left))
                        .build()
                        .toString();
                    webSocketHelper.sendBroadcastMessage(connection, timeLeftMessage);

                    Thread.sleep(TimeUnit.SECONDS.toMillis(1));
                }

                // Une fois sortis de la boucle (timeout ou réponses complètes) :
                gameBroadcastAction.broadcastAllChoices(connection);
                gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RESULTS);
                gameBroadcastAction.broadcastGameState(connection);
            }

        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                StartQuestionDisplay.class.getName(),
                "startQuestionDisplay",
                "Erreur pendant le timer question",
                e,
                new WebApplicationException("Failed to run question display timer", 500)
            );
            webSocketHelper.sendError(connection, e, "Échec du timer d’affichage des réponses");
        }
    }
}
