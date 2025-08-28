package fr.cgi.learninghub.flashquizz.model.gameQuestion;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Represents the API response payload for general game questions operations, delivering the game question data to the client.")
public class GameQuestionApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("beginDate")
    @NotNull
    private Instant beginDate;

    @JsonProperty("orderNum")
    @NotNull
    private Long orderNum;

    public GameQuestionApiResponse(GameQuestion gameQuestion) {
        this.setId(gameQuestion.getId())
                .setBeginDate(gameQuestion.getBeginDate())
                .setOrderNum(gameQuestion.getOrderNum());
    }

    public @NotNull Long getId() {
        return id;
    }

    public GameQuestionApiResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull Instant getBeginDate() {
        return beginDate;
    }

    public GameQuestionApiResponse setBeginDate(@NotNull Instant beginDate) {
        this.beginDate = beginDate;
        return this;
    }

    public @NotNull Long getOrderNum() {
        return orderNum;
    }

    public GameQuestionApiResponse setOrderNum(@NotNull Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }
}

