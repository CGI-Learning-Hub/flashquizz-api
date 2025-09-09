package fr.cgi.learninghub.flashquizz.service;

import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.exception.game.*;
import fr.cgi.learninghub.flashquizz.helper.SecurityHelper;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.game.GameApiResponse;
import fr.cgi.learninghub.flashquizz.model.game.UpdateGameRequest;
import fr.cgi.learninghub.flashquizz.repository.GameRepository;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import io.smallrye.mutiny.unchecked.Unchecked;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Random;

@Transactional
@ApplicationScoped
public class GameService {

    @Inject
    QuizzService quizzService;
    @Inject
    GameRepository gameRepository;
    @Inject
    SecurityHelper securityHelper;
    @Inject
    GameQuestionService gameQuestionService;
    @Inject
    QuestionService questionService;

    public Uni<Game> createGame(Long quizzId, String userId) {
        return quizzService.getQuizzById(quizzId)
            .flatMap(quizz -> securityHelper.checkOwnership(quizz)
                .flatMap(ignored -> gameRepository.existsActiveGame(quizzId)
                    .flatMap(exists -> {
                        // can't create 2 active games
                        if (exists) {
                            return Uni.createFrom().failure(new GameAlreadyExistException());
                        }

                        return generateUniqueGameCodeAsync()
                            .map(code -> new Game(quizz, code))
                            .flatMap(gameRepository::createGame);
                    })
                )
            )
            .flatMap(createdGame ->
                questionService.getAllQuestion(quizzId)
                    .onItem().transformToMulti(Multi.createFrom()::iterable)
                    .onItem().transformToUniAndConcatenate(question ->
                            gameQuestionService.createGameQuestion(createdGame, question)
                    )
                    .collect().asList()
                    .replaceWith(createdGame)
            );
    }

    public Uni<Game> getGameById(Long gameId) {
        return gameRepository.getGameById(gameId)
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getGameById",
                                String.format("Failed to get game %d", gameId),
                                new GameNotFoundException()
                        ));
    }

    public Uni<Game> getGameActiveByQuizzId(Long quizzId) {
        return gameRepository.getGameActiveByQuizzId(quizzId)
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                    this.getClass().getSimpleName(),
                    "getGameByQuizzId",
                    String.format("Failed to get game for quizz %d", quizzId),
                    new GameNotFoundException()
                ));
    }

    public Uni<Game> getGameByCode(String gameCode) {
        return gameRepository.getGameByCode(gameCode)
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "getGameByCode",
                                String.format("Failed to get game with code %s", gameCode),
                                new GameNotFoundException()
                        ));
    }

    public Uni<List<GameApiResponse>> getGamesByQuizzId(Long quizzId) {
        return quizzService.getQuizzById(quizzId)
            .onItem().transformToUni(quizz ->
                    securityHelper.checkOwnership(quizz)
                            .replaceWith(quizz)
            )
            .onItem().transformToUni(quizz ->
                    gameRepository.findByQuizzId(quizzId)
            )
            .onItem().transform(games ->
                    games.stream()
                            .map(GameApiResponse::new)
                            .toList()
            )
            .onFailure()
            .recoverWithUni(
                UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "getGamesByQuizzId",
                        String.format("Failed to get games by quizzId %d", quizzId),
                        new GameNotFoundException()
                )
            );
    }

    public Uni<Game> updateGame(Long quizzId, Long gameId, UpdateGameRequest updateGameRequest) {
        return this.getGameById(gameId)
                .onItem().transformToUni(game -> checkOwnership(game, quizzId))
                .flatMap(game -> gameRepository.updateGame(game, updateGameRequest))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "updateGame",
                                "Failed to update game",
                                new GameUpdateException()
                        )
                );

    }

    public Uni<Void> deleteGame(Long quizzId, Long gameId) {
        return gameRepository.getGameById(gameId)
                .onItem().transformToUni(game -> checkOwnership(game, quizzId))
                .chain(game -> gameRepository.deleteGame(gameId).chain(Unchecked.function(deletedSuccessfully -> {
                    if (!deletedSuccessfully) {
                        throw new GameDeleteException();
                    }
                    return Uni.createFrom().voidItem();
                })))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "deleteGame",
                                "Failed to delete game",
                                new GameDeleteException()
                        )
                );
    }

    private Uni<String> generateUniqueGameCodeAsync() {
        return Uni.createFrom().deferred(() -> {
            String code = String.format("%06d", new Random().nextInt(1_000_000));

            return gameRepository.existsByCode(code)
                    .flatMap(exists -> {
                        if (exists) {
                            return generateUniqueGameCodeAsync();
                        }
                        return Uni.createFrom().item(code);
                    });
        });
    }

    private Uni<Game> checkOwnership(Game game, Long quizzId) {
        if (!game.getQuizz().getId().equals(quizzId)) {
            return Uni.createFrom().failure(new GameQuizzMismatchException());
        }

        return securityHelper.checkOwnership(game.getQuizz())
                .replaceWith(game);
    }

    // This method is used in the WebSocket handler to get the game by code without reactive
    public Game getWebsocketGameByCode(String code) {
        return gameRepository.getWebsocketGameByCode(code);
    }

    // This method is used in the WebSocket handler to update the game by code without reactive
    public void updateWebsocketGameStatus(Game game, GameStatus status) {
        gameRepository.updateWebsocketGameStatus(game.getCode(), status);
    }

    public GameQuestion getCurrentQuestion(Game game) {
        Long currentQuestionOrder = game.getQuestionOrder();
        GameQuestion gameQuestion = gameQuestionService.getGameCurrentQuestion(game, currentQuestionOrder);
        if (gameQuestion == null) {
            return null;
        }
        return gameQuestion;
    }

    public Long getMaxQuestion(Game game) {
        return gameRepository.getMaxQuestion(game);
    }

    public Boolean isLastQuestion(Game game) {
        if (game == null) {
            return false;
        }
        Long currentOrder = game.getQuestionOrder();
        Long totalQuestions = getMaxQuestion(game);
        if (currentOrder == null || totalQuestions == null) {
            return false;
        }

        return currentOrder >= totalQuestions;
    }

    public void nextQuestion(Game game) {
        Long currentOrder = game.getQuestionOrder();
        Long totalQuestions = getMaxQuestion(game);
        if (currentOrder < totalQuestions) {
            gameRepository.updateQuestionOrder(game.getCode(), currentOrder + 1);
        }
    }

    public void startGame(Game game) {
        gameRepository.startGame(game.getCode());
    }

    public void stopGame(Game game) {
        gameRepository.stopGame(game.getCode());
    }
}
