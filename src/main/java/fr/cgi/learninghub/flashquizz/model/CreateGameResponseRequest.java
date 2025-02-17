package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Represents the API response payload after creating a game, providing outcome details and any relevant data.")
public class CreateGameResponseRequest {

    @JsonProperty("responseTime")
    @NotNull
    private Date responseTime;

    @JsonProperty("userId")
    @NotNull
    private Long userId;

    @JsonProperty("questionResponseId")
    @NotNull
    private Long questionChoiceId;

    public @NotNull Date getResponseTime() {
        return responseTime;
    }

    public CreateGameResponseRequest setResponseTime(@NotNull Date responseTime) {
        this.responseTime = responseTime;
        return this;
    }

    public @NotNull Long getUserId() {
        return userId;
    }

    public CreateGameResponseRequest setUserId(@NotNull Long userId) {
        this.userId = userId;
        return this;
    }

    public @NotNull Long getQuestionChoiceId() {
        return questionChoiceId;
    }

    public CreateGameResponseRequest setQuestionChoiceId(@NotNull Long questionChoiceId) {
        this.questionChoiceId = questionChoiceId;
        return this;
    }
}
