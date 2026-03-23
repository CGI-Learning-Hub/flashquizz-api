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
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameQuestion.GameQuestionWebsocketResponse;
import fr.cgi.learninghub.flashquizz.model.gameResponse.ChoiceCountResponse;
import fr.cgi.learninghub.flashquizz.service.GameQuestionService;
import fr.cgi.learninghub.flashquizz.service.GameResponseService;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.service.GameTimerService;
import fr.cgi.learninghub.flashquizz.service.GameUserService;
import fr.cgi.learninghub.flashquizz.service.RankingService;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class GameBroadcastAction {

    @Inject
    GameUserService gameUserService;

    @Inject
    GameQuestionService gameQuestionService;

    @Inject
    GameResponseService gameResponseService;

    @Inject
    GameService gameService;

    @Inject
    GameWebsocket gameWebsocket;

    @Inject
    WebSocketHelper webSocketHelper;

    @Inject
    RankingService rankingService;

    @Inject
    GameTimerService gameTimerService;

    private static final Logger log = LoggerFactory.getLogger(GameBroadcastAction.class);

    public void broadcastGameState(WebSocketConnection connection) {
        broadcastGameState(connection, true);
    }

    public void broadcastGameState(WebSocketConnection connection, boolean broadcastPublic) {
        final String code = connection.pathParam(Field.CODE);
        broadcastGameStateByCode(code, connection, broadcastPublic);
    }

    public void broadcastGameStateByCode(String code) {
        broadcastGameStateByCode(code, null, true);
    }

    public void broadcastAllChoices(WebSocketConnection connection) {
        broadcastAllChoices(connection, true);
    }

    public void broadcastAllChoices(WebSocketConnection connection, Boolean broadcastPublic) {
        final String code = connection.pathParam(Field.CODE);
        broadcastAllChoicesByCode(code, connection, broadcastPublic != null ? broadcastPublic : true);
    }

    public void broadcastAllChoicesByCode(String code) {
        broadcastAllChoicesByCode(code, null, true);
    }

    public void broadcastPlayerReconnected(WebSocketConnection connection, GameUser gameUser, Game game) {
        log.debug("[Flashquizz::GameBroadcastAction] Player reconnected for connection: {}", connection.id());
        if (game == null)
            return;

        safeSend(connection, Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.STATUS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.STATUS, game.getStatus().name()))
                .build()
                .toString());

        GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
        safeSend(connection, Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.CURRENT_QUESTION.name())
                .add(Field.PAYLOAD, currentQuestion != null
                        ? new GameQuestionWebsocketResponse(currentQuestion).toJsonObjectBuilder()
                        : Json.createObjectBuilder())
                .build()
                .toString());

        if (game.getStatus() == GameStatus.ANSWER_SELECTION) {
            if (currentQuestion == null)
                return;

            long questionTime = currentQuestion.getQuestion().getTime();
            boolean hasTimer = questionTime > 0;

            if (hasTimer) {
                Integer left = gameTimerService.getSecondsLeft(game.getCode());
                int timeToSend;
                if (left != null) {
                    timeToSend = Math.max(left, 0);
                } else {
                    timeToSend = -1;
                }

                safeSend(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.TIME_LEFT.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.TIME, timeToSend))
                        .build()
                        .toString());
            }

            broadcastAllChoices(connection, false);

            boolean isWordCloud = currentQuestion.getQuestion().getType() == QuestionType.WORD_CLOUD;

            if (isWordCloud) {
                List<GameResponse> userResponses = gameResponseService.getResponsesByUser(currentQuestion, gameUser);
                int maxWords = currentQuestion.getQuestion().getMaxWords();
                safeSend(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.STATUS.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.STATUS, game.getStatus().name())
                                .add(Field.USER_WORD_CLOUD_COUNT, userResponses.size())
                                .add(Field.MAX_WORDS, maxWords))
                        .build()
                        .toString());
            } else {
                GameResponse response = gameResponseService.getResponseByUserId(currentQuestion, gameUser);
                if (response != null) {
                    List<Choice> choices = response.getChoices();
                    safeSend(connection, Json.createObjectBuilder()
                            .add(Field.TYPE, WebsocketType.ANSWER.name())
                            .add(Field.PAYLOAD, Json.createObjectBuilder()
                                    .add(Field.CHOICE_ID,
                                            Json.createArrayBuilder(choices.stream().map(Choice::getId).toList())))
                            .build()
                            .toString());
                }
            }
        } else if (game.getStatus() == GameStatus.DISPLAY_RESULTS) {
            if (currentQuestion == null)
                return;

            broadcastAllChoices(connection, false);

            boolean isWordCloud = currentQuestion.getQuestion().getType() == QuestionType.WORD_CLOUD;

            if (isWordCloud) {
                List<GameResponse> userResponses = gameResponseService.getResponsesByUser(currentQuestion, gameUser);
                safeSend(connection, Json.createObjectBuilder()
                        .add(Field.TYPE, WebsocketType.STATUS.name())
                        .add(Field.PAYLOAD, Json.createObjectBuilder()
                                .add(Field.STATUS, game.getStatus().name())
                                .add(Field.USER_WORD_CLOUD_COUNT, userResponses.size()))
                        .build()
                        .toString());
            } else {
                GameResponse response = gameResponseService.getResponseByUserId(currentQuestion, gameUser);
                if (response != null) {
                    List<Choice> choices = response.getChoices();
                    safeSend(connection, Json.createObjectBuilder()
                            .add(Field.TYPE, WebsocketType.ANSWER.name())
                            .add(Field.PAYLOAD, Json.createObjectBuilder()
                                    .add(Field.CHOICE_ID,
                                            Json.createArrayBuilder(choices.stream().map(Choice::getId).toList())))
                            .build()
                            .toString());
                }
            }
        }
    }

    @Transactional
    public void broadcastAuthorReconnected(WebSocketConnection connection, Game game) {
        log.debug("[Flashquizz::GameBroadcastAction] Author reconnected for connection: {}", connection.id());

        List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(connection.pathParam(Field.CODE));

        safeSend(connection, Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, gameUsers.size()))
                .build()
                .toString());

        if (game != null && game.getStatus() == GameStatus.DISPLAY_RESULTS) {
            GameQuestion currentQuestion = gameService.getCurrentQuestion(game);

            List<Choice> choices = currentQuestion.getQuestion().getChoices();
            List<GameResponse> gameResponses = gameResponseService.getResponses(currentQuestion);
            List<ChoiceCountResponse> choicesCount = gameResponseService.getResponsesWithCount(choices, gameResponses);

            safeSend(connection, Json.createObjectBuilder()
                    .add(Field.TYPE, WebsocketType.ALL_ANSWERS.name())
                    .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_ANSWERS_SIZE, gameResponses.size()))
                    .build()
                    .toString());

            JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();
            choicesCount.forEach(cc -> arrayBuilder.add(
                    Json.createObjectBuilder()
                            .add(Field.CHOICE, cc.getChoice().toJsonObjectBuilder(true))
                            .add(Field.COUNT, cc.getCount())));

            safeSend(connection, Json.createObjectBuilder()
                    .add(Field.TYPE, WebsocketType.ALL_RESULTS.name())
                    .add(Field.PAYLOAD, arrayBuilder)
                    .build()
                    .toString());

            broadcastAllChoices(connection);
        }

        if (game != null
                && (game.getStatus() == GameStatus.DISPLAY_RANKING || game.getStatus() == GameStatus.QUIZ_ENDED)) {
            broadcastRankingToAuthor(connection, game);
        }
    }

    private void broadcastGameStateByCode(String code, WebSocketConnection targetIfPrivate, boolean broadcastPublic) {
        log.debug("[Flashquizz::GameBroadcastAction] Broadcasting game state for code: {}, public: {}", code,
                broadcastPublic);

        Game game = gameService.getWebsocketGameByCode(code);
        if (game == null) {
            log.warn("[Flashquizz::GameBroadcastAction] No game found for code {}", code);
            return;
        }

        WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);

        long membersCount = gameWebsocket.getConnectionsForCode(code)
                .values()
                .stream()
                .filter(c -> authorConnection == null || !c.id().equals(authorConnection.id()))
                .filter(c -> gameWebsocket.getUserIdFor(c) != null)
                .count();

        String updateMembersMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.MEMBERS_SIZE.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.MEMBERS, membersCount))
                .build()
                .toString();

        String maxQuestionMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.MAX_QUESTION.name())
                .add(Field.PAYLOAD,
                        Json.createObjectBuilder().add(Field.MAX_QUESTION, gameService.getMaxQuestion(game)))
                .build()
                .toString();

        safeSendToAuthorByCode(code, updateMembersMessage);

        if (broadcastPublic) {
            safeBroadcastByCode(code, maxQuestionMessage);
        } else if (targetIfPrivate != null) {
            safeSend(targetIfPrivate, maxQuestionMessage);
        }

        List<GameUser> gameUsers = gameUserService.getGameUsersByGameCode(code);
        String allPlayersMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, gameUsers.size()))
                .build()
                .toString();

        safeSendToAuthorByCode(code, allPlayersMessage);

        String statusMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.STATUS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.STATUS, game.getStatus().name()))
                .build()
                .toString();

        GameQuestion current = gameService.getCurrentQuestion(game);
        String currentQuestionMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.CURRENT_QUESTION.name())
                .add(Field.PAYLOAD, current != null
                        ? new GameQuestionWebsocketResponse(current).toJsonObjectBuilder()
                        : Json.createObjectBuilder())
                .build()
                .toString();

        if (broadcastPublic) {
            safeBroadcastByCode(code, statusMessage);
            safeBroadcastByCode(code, currentQuestionMessage);
        } else if (targetIfPrivate != null) {
            safeSend(targetIfPrivate, statusMessage);
            safeSend(targetIfPrivate, currentQuestionMessage);
        }
    }

    private void broadcastAllChoicesByCode(String code, WebSocketConnection targetIfPrivate, boolean broadcastPublic) {
        log.debug("[Flashquizz::GameBroadcastAction] Broadcasting all choices for code: {}, public: {}", code,
                broadcastPublic);

        Game game = gameService.getWebsocketGameByCode(code);
        if (game == null) {
            log.warn("[Flashquizz::GameBroadcastAction] No game found for code {}", code);
            return;
        }

        GameQuestion currentQuestion = gameService.getCurrentQuestion(game);
        if (currentQuestion == null) {
            log.warn("[Flashquizz::GameBroadcastAction] No current question for game {}", game.getId());
            return;
        }

        List<Choice> choices = gameQuestionService.getWebsocketChoices(currentQuestion.getId());
        JsonArray choicesArray = Json.createArrayBuilder(
                choices.stream()
                        .map(choice -> choice.toJsonObjectBuilder(!currentQuestion.getQuestion().isPoll()).build())
                        .toList())
                .build();

        String choicesMessage = Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.CHOICES_RESULTS.name())
                .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.CHOICES, choicesArray).build())
                .build()
                .toString();

        if (broadcastPublic) {
            safeBroadcastByCode(code, choicesMessage);
        } else if (targetIfPrivate != null) {
            safeSend(targetIfPrivate, choicesMessage);
        }
    }

    private void safeBroadcastByCode(String code, String message) {
        gameWebsocket.getConnectionsForCode(code).values().forEach(conn -> safeSend(conn, message));
    }

    private void safeSendToAuthorByCode(String code, String message) {
        WebSocketConnection author = gameWebsocket.getAuthorConnection(code);
        if (author != null) {
            safeSend(author, message);
        } else {
            log.debug("[Flashquizz::GameBroadcastAction] No author connected for code {}, skip author-only message.",
                    code);
        }
    }

    private void safeSend(WebSocketConnection connection, String message) {
        try {
            webSocketHelper.sendMessage(connection, message);
        } catch (Exception e) {
            log.warn("[Flashquizz::GameBroadcastAction] Failed to send to {}: {}", connection.id(), e.getMessage());
        }
    }

    public void broadcastRankingToAuthor(WebSocketConnection connection, Game game) {
        String code = connection.pathParam(Field.CODE);
        JsonArrayBuilder arrayBuilder = rankingService.buildAllRanksPayload(code, game);

        webSocketHelper.sendMessageToAuthor(connection, Json.createObjectBuilder()
                .add(Field.TYPE, WebsocketType.ALL_RANKS.name())
                .add(Field.PAYLOAD, arrayBuilder)
                .build()
                .toString());
    }
}
