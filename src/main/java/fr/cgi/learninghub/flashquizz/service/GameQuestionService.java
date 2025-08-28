package fr.cgi.learninghub.flashquizz.service;

import java.time.Instant;
import java.util.List;

import fr.cgi.learninghub.flashquizz.entities.Choice;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.exception.gameQuestion.GameQuestionCreateException;
import fr.cgi.learninghub.flashquizz.exception.gameQuestion.GameQuestionNotFoundException;
import fr.cgi.learninghub.flashquizz.exception.gameQuestion.GameQuestionUpdateException;
import fr.cgi.learninghub.flashquizz.helper.UniFailureHelper;
import fr.cgi.learninghub.flashquizz.model.gameQuestion.UpdateGameQuestionRequest;
import fr.cgi.learninghub.flashquizz.repository.GameQuestionRepository;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@Transactional
@ApplicationScoped
public class GameQuestionService {

    @Inject
    GameQuestionRepository gameQuestionRepository;

    public Uni<GameQuestion> createGameQuestion(Game game, Question question) {
        GameQuestion gameQuestion = new GameQuestion(game, question);
        return gameQuestionRepository.createGameQuestion(gameQuestion)
                .onFailure()
                .recoverWithUni(
                    UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "createGameQuestion",
                        "Failed to create game question",
                        new GameQuestionCreateException()
                ));
    }

    public Uni<GameQuestion> getGameQuestionById(Long gameQuestionId) {
        return gameQuestionRepository.getGameQuestionById(gameQuestionId)
                .onItem().ifNull().fail()
                .onFailure()
                .recoverWithUni(
                    UniFailureHelper.recoverFailureWithLog(
                        this.getClass().getSimpleName(),
                        "getGameQuestionById",
                        String.format("Failed to get game question %d", gameQuestionId),
                        new GameQuestionNotFoundException()
                    ));
    }

    public Uni<GameQuestion> updateGameQuestion(UpdateGameQuestionRequest updateGameQuestionRequest, Long gameQuestionId) {
        return this.getGameQuestionById(gameQuestionId)
                .chain(gameQuestion -> gameQuestionRepository.updateGameQuestion(gameQuestion, updateGameQuestionRequest))
                .onFailure()
                .recoverWithUni(
                        UniFailureHelper.recoverFailureWithLog(
                                this.getClass().getSimpleName(),
                                "updateGameQuestion",
                                "Failed to update game question",
                                new GameQuestionUpdateException()
                        )
                );
    }

    // This method retrieves the current question for the game based on the game's question order for websocket only
    public GameQuestion getGameCurrentQuestion(Game game, Long currentQuestionOrder) {
        return gameQuestionRepository.getGameCurrentQuestion(game.getId(), currentQuestionOrder);
    }

    public void startQuestion(GameQuestion gameQuestion) {
        Instant now = Instant.now();
        gameQuestionRepository.updateBeginDate(gameQuestion.getId(), now);
        gameQuestion.setBeginDate(now);
    }

    public List<Choice> getWebsocketChoices(Long gameQuestionId) {
        return gameQuestionRepository.getWebsocketChoices(gameQuestionId);
    }
}
