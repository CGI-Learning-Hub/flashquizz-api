package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.stream.Collectors;

public class ResponseQuestion {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("type")
    @NotNull
    private QuestionType type;

    @JsonProperty("order_num")
    @NotNull
    private Long orderNum;

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("time")
    @NotNull
    private Long time;

    @JsonProperty("poll")
    @NotNull
    private boolean poll;

    @JsonProperty("points")
    @NotNull
    private boolean points;

    @JsonProperty("question_text")
    @NotNull
    private String questionText;

    @JsonProperty("media_file")
    private String mediaFile;

    @JsonProperty("media_link")
    private String mediaLink;

    @JsonProperty("responses")
    @NotNull
    private List<CreateResponseBody> questionResponses;

    public ResponseQuestion(Question question) {
        this.setId(question.getId())
                .setType(question.getType())
                .setOrderNum(question.getOrderNum())
                .setTitle(question.getTitle())
                .setTime(question.getTime())
                .setPoll(question.isPoll())
                .setPoints(question.isPoints())
                .setQuestionText(question.getQuestionText())
                .setMediaFile(question.getMediaFile())
                .setMediaLink(question.getMediaLink())
                .setQuestionResponses(question.getQuestionResponses().stream().map(CreateResponseBody::new).collect(Collectors.toList()));
    }

    public ResponseQuestion() {}

    public Long getId() {
        return id;
    }

    public ResponseQuestion setId(Long id) {
        this.id = id;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public ResponseQuestion setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public Long getOrderNum() {
        return orderNum;
    }

    public ResponseQuestion setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public ResponseQuestion setTitle(String title) {
        this.title = title;
        return this;
    }

    public Long getTime() {
        return time;
    }

    public ResponseQuestion setTime(Long time) {
        this.time = time;
        return this;
    }

    public boolean isPoll() {
        return poll;
    }

    public ResponseQuestion setPoll(boolean poll) {
        this.poll = poll;
        return this;
    }

    public boolean isPoints() {
        return points;
    }

    public ResponseQuestion setPoints(boolean points) {
        this.points = points;
        return this;
    }

    public String getQuestionText() {
        return questionText;
    }

    public ResponseQuestion setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    public String getMediaFile() {
        return mediaFile;
    }

    public ResponseQuestion setMediaFile(String mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public String getMediaLink() {
        return mediaLink;
    }

    public ResponseQuestion setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateResponseBody> getQuestionResponses() {
        return questionResponses;
    }

    public ResponseQuestion setQuestionResponses(List<CreateResponseBody> responses) {
        this.questionResponses = responses;
        return this;
    }
}
