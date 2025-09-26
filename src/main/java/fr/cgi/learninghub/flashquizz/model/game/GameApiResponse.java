package fr.cgi.learninghub.flashquizz.model.game;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.model.gameUser.GameUserApiResponse;
import fr.cgi.learninghub.flashquizz.model.quizz.HomeQuizzApiResponse;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Schema(description = "Represents the API response payload for general game-related operations, delivering the game data to the client.")
public class GameApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("createdDate")
    @NotNull
    private Date createdDate;

    @JsonProperty("code")
    @NotNull
    private String code;

    @JsonProperty("startedDate")
    private Date startedDate;

    @JsonProperty("finishedDate")
    private Date finishedDate;

    @JsonProperty("questionOrder")
    @NotNull
    private Long questionOrder;

    @JsonProperty("quizz")
    @NotNull
    private HomeQuizzApiResponse quizz;

    @JsonProperty("gameUsers")
    @NotNull
    private List<GameUserApiResponse> gameUsers;

    public GameApiResponse() {}

    public GameApiResponse(Game game) {
        this.setId(game.getId())
                .setCode(game.getCode())
                .setFinishedDate(game.getFinishedDate())
                .setStartedDate(game.getStartedDate())
                .setQuestionOrder(game.getQuestionOrder())
                .setCreatedDate(game.getCreatedDate())
                .setQuizz(new HomeQuizzApiResponse(game.getQuizz()))
                .setGameUsers(
                        game.getGameUsers() == null ? List.of()
                                : game.getGameUsers().stream()
                                .map(GameUserApiResponse::new)
                                .collect(Collectors.toList())
                );
    }

    public @NotNull Long getId() {
        return id;
    }

    public GameApiResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull Date getCreatedDate() {
        return createdDate;
    }

    public GameApiResponse setCreatedDate(@NotNull Date createdDate) {
        this.createdDate = createdDate;
        return this;
    }

    public @NotNull String getCode() {
        return code;
    }

    public GameApiResponse setCode(@NotNull String code) {
        this.code = code;
        return this;
    }

    public Date getStartedDate() {
        return startedDate;
    }

    public GameApiResponse setStartedDate(Date startedDate) {
        this.startedDate = startedDate;
        return this;
    }

    public Date getFinishedDate() {
        return finishedDate;
    }

    public GameApiResponse setFinishedDate(Date finishedDate) {
        this.finishedDate = finishedDate;
        return this;
    }

    public @NotNull Long getQuestionOrder() {
        return questionOrder;
    }

    public GameApiResponse setQuestionOrder(@NotNull Long questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }

    public @NotNull HomeQuizzApiResponse getQuizz() {
        return quizz;
    }

    public GameApiResponse setQuizz(@NotNull HomeQuizzApiResponse quizz) {
        this.quizz = quizz;
        return this;
    }

    public @NotNull List<GameUserApiResponse> getGameUsers() {
        return gameUsers;
    }

    public GameApiResponse setGameUsers(@NotNull List<GameUserApiResponse> gameUsers) {
        this.gameUsers = gameUsers;
        return this;
    }
}
