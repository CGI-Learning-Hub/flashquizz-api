package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import jakarta.validation.constraints.NotNull;

public class CreateQuestionBody {

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("type")
    @NotNull
    private QuestionType type;

    @JsonProperty("order_num")
    @NotNull
    private Long orderNum;

    @JsonProperty("time")
    @NotNull
    private Long time;

    @JsonProperty("poll")
    @NotNull
    private boolean isPoll;

    @JsonProperty("points")
    @NotNull
    private boolean isPoints;

    @JsonProperty("question_text")
    @NotNull
    private String questionText;

    @JsonProperty("media")
    @NotNull
    private String media;

    public @NotNull String getTitle() {
        return title;
    }

    public CreateQuestionBody setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    public @NotNull QuestionType getType() {
        return type;
    }

    public CreateQuestionBody setType(@NotNull QuestionType type) {
        this.type = type;
        return this;
    }

    public @NotNull Long getOrderNum() {
        return orderNum;
    }

    public CreateQuestionBody setOrderNum(@NotNull Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public @NotNull Long getTime() {
        return time;
    }

    public CreateQuestionBody setTime(@NotNull Long time) {
        this.time = time;
        return this;
    }

    @NotNull
    public boolean isPoll() {
        return isPoll;
    }

    public CreateQuestionBody setPoll(@NotNull boolean poll) {
        isPoll = poll;
        return this;
    }

    @NotNull
    public boolean isPoints() {
        return isPoints;
    }

    public CreateQuestionBody setPoints(@NotNull boolean points) {
        isPoints = points;
        return this;
    }

    public @NotNull String getQuestionText() {
        return questionText;
    }

    public CreateQuestionBody setQuestionText(@NotNull String questionText) {
        this.questionText = questionText;
        return this;
    }

    public @NotNull String getMedia() {
        return media;
    }

    public CreateQuestionBody setMedia(@NotNull String media) {
        this.media = media;
        return this;
    }
}
