package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Represents the request payload for updating game details, containing the fields required for modifications.")
public class UpdateGameRequest {

    @JsonProperty("started")
    @NotNull
    private Date started;

    @JsonProperty("finished")
    @NotNull
    private Date finished;

    @JsonProperty("questionOrder")
    @NotNull
    private Long questionOrder;

    public @NotNull Date getStarted() {
        return started;
    }

    public UpdateGameRequest setStarted(@NotNull Date started) {
        this.started = started;
        return this;
    }

    public @NotNull Date getFinished() {
        return finished;
    }

    public UpdateGameRequest setFinished(@NotNull Date finished) {
        this.finished = finished;
        return this;
    }

    public @NotNull Long getQuestionOrder() {
        return questionOrder;
    }

    public UpdateGameRequest setQuestionOrder(@NotNull Long questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }
}
