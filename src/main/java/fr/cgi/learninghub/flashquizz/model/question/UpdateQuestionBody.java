package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import jakarta.validation.constraints.NotNull;

public class UpdateQuestionBody {


    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("type")
    @NotNull
    private QuestionType type;

    @JsonProperty("order_num")
    @NotNull
    private int orderNum;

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



    public @NotNull QuestionType getType() {
        return type;
    }

    public UpdateQuestionBody setType(@NotNull QuestionType type) {
        this.type = type;
        return this;
    }

    @NotNull
    public int getOrderNum() {
        return orderNum;
    }

    public UpdateQuestionBody setOrderNum(@NotNull int orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public UpdateQuestionBody setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    @NotNull
    public int getTime() {
        return time;
    }

    public UpdateQuestionBody setTime(@NotNull int time) {
        this.time = time;
        return this;
    }

    @NotNull
    public boolean isPoll() {
        return poll;
    }

    public UpdateQuestionBody setPoll(@NotNull boolean poll) {
        this.poll = poll;
        return this;
    }

    @NotNull
    public boolean isPoints() {
        return points;
    }

    public UpdateQuestionBody setPoints(@NotNull boolean points) {
        this.points = points;
        return this;
    }

    public @NotNull String getQuestionText() {
        return questionText;
    }

    public UpdateQuestionBody setQuestionText(@NotNull String questionText) {
        this.questionText = questionText;
        return this;
    }

    public @NotNull String getMedia() {
        return media;
    }

    public UpdateQuestionBody setMedia(@NotNull String media) {
        this.media = media;
        return this;
    }

}
