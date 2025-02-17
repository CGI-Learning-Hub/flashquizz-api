package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Represents the API response payload for general game-related operations, delivering the game data to the client.")
public class GameApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("createDate")
    @NotNull
    private Date createdDate;

    @JsonProperty("code")
    @NotNull
    private String code;

    @JsonProperty("started")
    @NotNull
    private Date started;

    @JsonProperty("finished")
    @NotNull
    private Date finished;

    @JsonProperty("questionOrder")
    @NotNull
    private Long questionOrder;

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

    public @NotNull Date getStarted() {
        return started;
    }

    public GameApiResponse setStarted(@NotNull Date started) {
        this.started = started;
        return this;
    }

    public @NotNull Date getFinished() {
        return finished;
    }

    public GameApiResponse setFinished(@NotNull Date finished) {
        this.finished = finished;
        return this;
    }

    public @NotNull Long getQuestionOrder() {
        return questionOrder;
    }

    public GameApiResponse setQuestionOrder(@NotNull Long questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }
}
