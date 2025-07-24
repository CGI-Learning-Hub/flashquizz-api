package fr.cgi.learninghub.flashquizz.model.game;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.cgi.learninghub.flashquizz.enums.GameStatus;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;
import java.util.Optional;

@Schema(description = "Represents the request payload for updating game details, with optional fields to allow partial updates.")
public class UpdateGameRequest {

    @JsonProperty("startedDate")
    private Optional<Date> startedDate = Optional.empty();

    @JsonProperty("finishedDate")
    private Optional<Date> finishedDate = Optional.empty();

    @JsonProperty("questionOrder")
    private Optional<Long> questionOrder = Optional.empty();

    @JsonProperty("status")
    private Optional<GameStatus> status = Optional.empty();

    public UpdateGameRequest() {}

    public Optional<Date> getStartedDate() {
        return startedDate;
    }

    public UpdateGameRequest setStartedDate(Optional<Date> startedDate) {
        this.startedDate = startedDate;
        return this;
    }

    public Optional<Date> getFinishedDate() {
        return finishedDate;
    }

    public UpdateGameRequest setFinishedDate(Optional<Date> finishedDate) {
        this.finishedDate = finishedDate;
        return this;
    }

    public Optional<Long> getQuestionOrder() {
        return questionOrder;
    }

    public UpdateGameRequest setQuestionOrder(Optional<Long> questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }

    public Optional<GameStatus> getStatus() {
        return status;
    }

    public UpdateGameRequest setStatus(Optional<GameStatus> status) {
        this.status = status;
        return this;
    }
}
