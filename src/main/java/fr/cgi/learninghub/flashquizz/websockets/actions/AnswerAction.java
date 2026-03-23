package fr.cgi.learninghub.flashquizz.websockets.actions;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.ChoiceService;
import fr.cgi.learninghub.flashquizz.service.GameResponseService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class AnswerAction implements MessageAction {

    @Inject GameService gameService;
    @Inject GameUserService gameUserService;
    @Inject ChoiceService choiceService;
    @Inject GameResponseService gameResponseService;
    @Inject WebSocketHelper webSocketHelper;
    @Inject GameBroadcastAction gameBroadcastAction;
    @Inject GameWebsocket gameWebsocket;

    private static final Logger log = LoggerFactory.getLogger(AnswerAction.class);

    @Override
    public WebsocketType type() {
        return WebsocketType.ANSWER;
    }

    @Override
    public void handle(WebSocketConnection connection, JsonObject payload) {
        log.debug("[Flashquizz::AnswerAction] Received answer request from connection: {}", connection.id());
        try {
            Instant responseTime = Instant.now();
            Long userId = gameWebsocket.getUserIdFor(connection);
            if (userId == null) {
                webSocketHelper.sendError(connection, "Unknown user");
                return;
            }
            GameUser user = gameUserService.getById(userId);
            if (!user.isActive()) {
                webSocketHelper.sendError(connection, "User is unactive");
                return;
            }
            String code = connection.pathParam(Field.CODE);
            Game game = gameService.getWebsocketGameByCode(code);
            GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
            if (currentQuestion == null) {
                webSocketHelper.sendError(connection, "Any question is started");
                return;
            }
            if (game.getStatus() != GameStatus.ANSWER_SELECTION) {
                webSocketHelper.sendError(connection, "Game is not in answer selection status");
                return;
            }

            boolean isWordCloud = currentQuestion.getQuestion().getType() == QuestionType.WORD_CLOUD;

            if (isWordCloud) {
                List<GameResponse> userResponses = gameResponseService.getResponsesByUser(currentQuestion, user);
                int maxWords = currentQuestion.getQuestion().getMaxWords() != null
                        ? currentQuestion.getQuestion().getMaxWords()
                        : 1;

                if (maxWords != -1 && userResponses.size() >= maxWords) {
                    webSocketHelper.sendError(connection, "Max words reached");
                    return;
                }

                String word = payload.getString(Field.WORD_CLOUD_ANSWER);
                gameResponseService.createWordCloudResponse(currentQuestion, user, word, responseTime);

                Map<String, Long> wordCounts = gameResponseService.getWordCloudAnswers(currentQuestion);
                long totalAnswers = wordCounts.values().stream().mapToLong(Long::longValue).sum();

                JsonObjectBuilder wordMapBuilder = Json.createObjectBuilder();
                wordCounts.forEach((w, count) -> wordMapBuilder.add(w, count));

                webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.ALL_ANSWERS.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.ALL_ANSWERS_SIZE, totalAnswers)
                                .add(Field.WORD_CLOUD_ANSWERS, wordMapBuilder))
                        .build()
                        .toString());

                webSocketHelper.sendMessage(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.ANSWER.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.WORD_CLOUD_ANSWER, word)
                                .add(Field.USER_WORD_CLOUD_COUNT, userResponses.size() + 1))
                        .build()
                        .toString());

            } else {
                List<Long> choiceIds = new ArrayList<>();
                JsonValue raw = payload.get(Field.CHOICE_ID);
                if (raw.getValueType() == JsonValue.ValueType.ARRAY) {
                    for (JsonValue choiceId : payload.getJsonArray(Field.CHOICE_ID)) {
                        choiceIds.add(((JsonNumber) choiceId).longValue());
                    }
                } else {
                    choiceIds.add(payload.getJsonNumber(Field.CHOICE_ID).longValue());
                }

                List<Choice> choices = choiceIds.stream()
                        .map(choiceService::getWebsocketChoiceById)
                        .collect(Collectors.toList());

                Boolean isScoreable = !currentQuestion.getQuestion().isPoll() && currentQuestion.getQuestion().isScoreable();

                if (isScoreable) {
                    Integer points = gameResponseService.calculatePoints(choices, currentQuestion, responseTime);
                    gameResponseService.createGameResponse(currentQuestion, user, choices, points, responseTime);
                    gameUserService.addPoints(user, points);
                } else {
                    gameResponseService.createGameResponse(currentQuestion, user, choices, 0, responseTime);
                }

                List<GameResponse> gameResponses = gameResponseService.getResponses(currentQuestion);

                webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.ALL_ANSWERS.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_ANSWERS_SIZE, gameResponses.size()))
                        .build()
                        .toString());

                JsonArrayBuilder arr = Json.createArrayBuilder();
                choiceIds.forEach(arr::add);

                webSocketHelper.sendMessage(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.ANSWER.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.CHOICE_ID, arr.build()))
                        .build()
                        .toString());
            }

            gameBroadcastAction.broadcastGameState(connection);
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                    AnswerAction.class.getName(),
                    "answer",
                    "Failed to answer",
                    e,
                    new WebApplicationException("Failed to answer", 500));
            webSocketHelper.sendError(connection, e, "Failed to handle answer request");
        }
    }
}