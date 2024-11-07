package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public class UpdateGameBody {

    @JsonProperty("started")
    @NotNull
    private Date started;

    @JsonProperty("finished")
    @NotNull
    private Date finished;

    @JsonProperty("question_order")
    @NotNull
    private Long questionOrder;

    public @NotNull Date getStarted() {
        return started;
    }

    public UpdateGameBody setStarted(@NotNull Date started) {
        this.started = started;
        return this;
    }

    public @NotNull Date getFinished() {
        return finished;
    }

    public UpdateGameBody setFinished(@NotNull Date finished) {
        this.finished = finished;
        return this;
    }

    public @NotNull Long getQuestionOrder() {
        return questionOrder;
    }

    public UpdateGameBody setQuestionOrder(@NotNull Long questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }
}
