package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class ResponseQuestion {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("type")
    @NotNull
    private QuestionType type;

    @JsonProperty("order_num")
    @NotNull
    private int orderNum;

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("time")
    @NotNull
    private int time;

    @JsonProperty("poll")
    @NotNull
    private boolean poll;

    @JsonProperty("points")
    @NotNull
    private boolean points;

    @JsonProperty("question_text")
    @NotNull
    private String questionText;

    @JsonProperty("media")
    @NotNull
    private String media;

    @JsonProperty("responses")
    @NotNull
    private List<CreateResponseBody> responses;

    public @NotNull Long getId() {
        return id;
    }

    public ResponseQuestion setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull QuestionType getType() {
        return type;
    }

    public ResponseQuestion setType(@NotNull QuestionType type) {
        this.type = type;
        return this;
    }

    @NotNull
    public int getOrderNum() {
        return orderNum;
    }

    public ResponseQuestion setOrderNum(@NotNull int orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public ResponseQuestion setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    @NotNull
    public int getTime() {
        return time;
    }

    public ResponseQuestion setTime(@NotNull int time) {
        this.time = time;
        return this;
    }

    @NotNull
    public boolean isPoll() {
        return poll;
    }

    public ResponseQuestion setPoll(@NotNull boolean poll) {
        this.poll = poll;
        return this;
    }

    @NotNull
    public boolean isPoints() {
        return points;
    }

    public ResponseQuestion setPoints(@NotNull boolean points) {
        this.points = points;
        return this;
    }

    public @NotNull String getQuestionText() {
        return questionText;
    }

    public ResponseQuestion setQuestionText(@NotNull String questionText) {
        this.questionText = questionText;
        return this;
    }

    public @NotNull String getMedia() {
        return media;
    }

    public ResponseQuestion setMedia(@NotNull String media) {
        this.media = media;
        return this;
    }

    public @NotNull List<CreateResponseBody> getResponses() {
        return responses;
    }

    public ResponseQuestion setResponses(@NotNull List<CreateResponseBody> responses) {
        this.responses = responses;
        return this;
    }
}
