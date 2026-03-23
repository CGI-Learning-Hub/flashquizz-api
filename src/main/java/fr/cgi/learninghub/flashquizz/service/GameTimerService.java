package fr.cgi.learninghub.flashquizz.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.GameResponse;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.helper.LogHelper;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.model.gameResponse.ChoiceCountResponse;
import fr.cgi.learninghub.flashquizz.resolver.HibernateSchemaTenantResolver;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import fr.cgi.learninghub.flashquizz.websockets.actions.GameBroadcastAction;
import fr.cgi.learninghub.flashquizz.websockets.actions.StartNextQuestionAction;
import io.quarkus.websockets.next.WebSocketConnection;
import io.vertx.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped
public class GameTimerService {

  private static final Logger log = LoggerFactory.getLogger(GameTimerService.class);

  @Inject Vertx vertx;
  @Inject GameService gameService;
  @Inject GameQuestionService gameQuestionService;
  @Inject GameResponseService gameResponseService;
  @Inject GameUserService gameUserService;
  @Inject WebSocketHelper webSocketHelper;
  @Inject GameBroadcastAction gameBroadcastAction;
  @Inject GameWebsocket gameWebsocket;
  @Inject StartNextQuestionAction startNextQuestionAction;

  @Inject
  @PersistenceUnitExtension
  HibernateSchemaTenantResolver tenantResolver;

  private final Map<String, Long> periodicIds = new ConcurrentHashMap<>();
  private final Map<String, AtomicInteger> secondsLeftByCode = new ConcurrentHashMap<>();

  public Integer getSecondsLeft(String code) {
    AtomicInteger v = secondsLeftByCode.get(code);
    return v == null ? null : v.get();
  }

  @ActivateRequestContext
  @Transactional
  public void startCountdown(String code) {
    log.debug("[Flashquizz::GameTimerService::startCountdown] Received start countdown request for game: {}", code);
    try {
      Game game = gameService.getWebsocketGameByCode(code);
      gameService.updateWebsocketGameStatus(game, GameStatus.COUNTDOWN);

      webSocketHelper.sendToAuthorIfPresent(code, Json.createObjectBuilder()
              .add(Field.TYPE, WebsocketType.ALL_ANSWERS.name())
              .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_ANSWERS_SIZE, 0))
              .build().toString());

      gameBroadcastAction.broadcastGameStateByCode(code);

      String currentTenant = tenantResolver.getTenantForGame(code);
      if (currentTenant == null) {
        currentTenant = tenantResolver.resolveTenantId();
        tenantResolver.registerTenantForGame(code, currentTenant);
      }
      final String tenant = currentTenant;

      vertx.setTimer(3000, id -> vertx.executeBlocking((Callable<Void>) () -> {
        try {
          tenantResolver.setThreadLocalTenant(tenant);
          startQuestionDisplay(code);
          return null;
        } catch (Throwable t) {
          throw t;
        } finally {
          tenantResolver.clearThreadLocalTenant();
        }
      }));
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
              GameTimerService.class.getName(),
              "startCountdown",
              "Failed to start countdown action",
              e,
              new WebApplicationException("Failed to start countdown action", 500));
    }
  }

  @ActivateRequestContext
  @Transactional
  public void startQuestionDisplay(String code) {
    try {
      log.debug("[Flashquizz::GameTimerService::startQuestionDisplay] Received start question display request for game: {}", code);
      Game game = gameService.getWebsocketGameByCode(code);
      gameService.updateWebsocketGameStatus(game, GameStatus.ANSWER_SELECTION);

      GameQuestion current = gameService.getCurrentQuestion(game);
      final Long currentQuestionId = current.getId();
      gameQuestionService.startQuestion(current);

      int players = gameUserService.getGameUsersByGameCode(code).size();
      webSocketHelper.sendToAuthorIfPresent(code, Json.createObjectBuilder()
              .add(Field.TYPE, WebsocketType.ALL_PLAYERS.name())
              .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.ALL_PLAYERS_SIZE, players))
              .build().toString());

      gameBroadcastAction.broadcastGameStateByCode(code);

      int duration = current.getQuestion().getTime().intValue();
      if (duration <= 0 || current.getQuestion().getType() == QuestionType.PRESENTATION) {
        // Wait author click to continue
        return;
      }

      AtomicInteger secondsLeft = new AtomicInteger(duration);
      secondsLeftByCode.put(code, secondsLeft);

      String currentTenant = tenantResolver.getTenantForGame(code);
      if (currentTenant == null) {
        currentTenant = tenantResolver.resolveTenantId();
        tenantResolver.registerTenantForGame(code, currentTenant);
      }
      final String tenant = currentTenant;
      final boolean isWordCloud = current.getQuestion().getType() == QuestionType.WORD_CLOUD;

      long periodicId = vertx.setPeriodic(1000, tId -> {
        vertx.executeBlocking((Callable<Void>) () -> {
          try {
            tenantResolver.setThreadLocalTenant(tenant);

            int responses  = countResponses(currentQuestionId);
            int allPlayers = countPlayers(code);
            boolean everyoneAnswered = !isWordCloud && (allPlayers > 0) && (responses >= allPlayers);

            if (everyoneAnswered) {
              webSocketHelper.broadcastByCode(code, Json.createObjectBuilder()
                      .add(Field.TYPE, WebsocketType.TIME_LEFT.name())
                      .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.TIME, 0))
                      .build().toString());
              cancelPeriodic(code);
              vertx.executeBlocking((Callable<Void>) () -> {
                try {
                  tenantResolver.setThreadLocalTenant(tenant);
                  startResultsServer(code);
                  return null;
                } catch (Throwable t) {
                  log.error("startResultsServer failed for {}", code, t);
                  throw t;
                } finally {
                  tenantResolver.clearThreadLocalTenant();
                }
              });
            } else {
              int left = secondsLeft.decrementAndGet();
              webSocketHelper.broadcastByCode(code, Json.createObjectBuilder()
                      .add(Field.TYPE, WebsocketType.TIME_LEFT.name())
                      .add(Field.PAYLOAD, Json.createObjectBuilder().add(Field.TIME, Math.max(left, 0)))
                      .build().toString());
              if (left <= 0) {
                cancelPeriodic(code);
                vertx.executeBlocking((Callable<Void>) () -> {
                  try {
                    tenantResolver.setThreadLocalTenant(tenant);
                    startResultsServer(code);
                    return null;
                  } catch (Throwable t) {
                    log.error("startResultsServer failed for {}", code, t);
                    throw t;
                  } finally {
                    tenantResolver.clearThreadLocalTenant();
                  }
                });
              }
            }
            return null;
          } catch (Throwable t) {
            log.error("Error in question timer for {}", code, t);
            throw t;
          } finally {
            tenantResolver.clearThreadLocalTenant();
          }
        });
      });

      periodicIds.put(code, periodicId);

    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
              GameTimerService.class.getName(),
              "startQuestionDisplay",
              "Failed to start question display action",
              e,
              new WebApplicationException("Failed to start question display action", 500));
    }
  }

  @ActivateRequestContext
  @Transactional
  public void startResultsServer(String code) {
    log.debug("[Flashquizz::GameTimerService::startResultsServer] Received start result request for game: {}", code);
    try {
      Game game = gameService.getWebsocketGameByCode(code);
      GameQuestion current = gameService.getCurrentQuestion(game);

      if (current.getQuestion().getType() == QuestionType.PRESENTATION) {
        if (game.getQuizz().getDisplayRanking() == DisplayRanking.EVERYTIME) {
          gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RANKING);
          gameBroadcastAction.broadcastGameStateByCode(code);
        } else {
          WebSocketConnection authorConnection = gameWebsocket.getAuthorConnection(code);
          startNextQuestionAction.handle(authorConnection, null);
        }
        return;
      }

      gameService.updateWebsocketGameStatus(game, GameStatus.DISPLAY_RESULTS);
      List<Choice> choices = current.getQuestion().getChoices();
      List<GameResponse> gameResponses = gameResponseService.getResponses(current);
      List<ChoiceCountResponse> choicesCount = gameResponseService.getResponsesWithCount(choices, gameResponses);

      var arr = Json.createArrayBuilder();
      choicesCount.forEach(cc -> arr.add(Json.createObjectBuilder()
              .add(Field.CHOICE, cc.getChoice().toJsonObjectBuilder(true))
              .add(Field.COUNT, cc.getCount())));

      webSocketHelper.sendToAuthorIfPresent(code, Json.createObjectBuilder()
              .add(Field.TYPE, WebsocketType.ALL_RESULTS.name())
              .add(Field.PAYLOAD, arr)
              .build().toString());

      gameBroadcastAction.broadcastAllChoicesByCode(code);
      gameBroadcastAction.broadcastGameStateByCode(code);
    } catch (Exception e) {
      LogHelper.handleWebsocketFailure(
              GameTimerService.class.getName(),
              "startResultsServer",
              "Failed to start results action",
              e,
              new WebApplicationException("Failed to start results action", 500));
    } finally {
      secondsLeftByCode.remove(code);
    }
  }

  public void cancelPeriodic(String code) {
    Long id = periodicIds.remove(code);
    if (id != null) {
      vertx.cancelTimer(id);
    }
  }

  @ActivateRequestContext
  @Transactional()
  public int countResponses(Long gameQuestionId) {
    return gameResponseService.getResponsesByGameQuestionId(gameQuestionId).size();
  }

  @ActivateRequestContext
  @Transactional()
  public int countPlayers(String code) {
    return gameUserService.getGameUsersByGameCode(code).size();
  }
}