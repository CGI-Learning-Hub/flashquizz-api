package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public class CreateGameResponseBody {

    @JsonProperty("response_time")
    @NotNull
    private Date responseTime;

    @JsonProperty("user_id")
    @NotNull
    private Long userId;

    @JsonProperty("question_response_id")
    @NotNull
    private Long questionResponseId;

    public @NotNull Date getResponseTime() {
        return responseTime;
    }

    public CreateGameResponseBody setResponseTime(@NotNull Date responseTime) {
        this.responseTime = responseTime;
        return this;
    }

    public @NotNull Long getUserId() {
        return userId;
    }

    public CreateGameResponseBody setUserId(@NotNull Long userId) {
        this.userId = userId;
        return this;
    }

    public @NotNull Long getQuestionResponseId() {
        return questionResponseId;
    }

    public CreateGameResponseBody setQuestionResponseId(@NotNull Long questionResponseId) {
        this.questionResponseId = questionResponseId;
        return this;
    }
}
