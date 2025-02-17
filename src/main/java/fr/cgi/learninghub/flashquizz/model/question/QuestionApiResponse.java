package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Question;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.stream.Collectors;

@Schema(description="Represents the API response payload for question-related operations, delivering the question data to the client.")
public class QuestionApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("type")
    @NotNull
    private QuestionType type;

    @JsonProperty("orderNum")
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

    @JsonProperty("questionText")
    @NotNull
    private String questionText;

    @JsonProperty("mediaFile")
    private String mediaFile;

    @JsonProperty("mediaLink")
    private String mediaLink;

    @JsonProperty("choices")
    @NotNull
    private List<CreateChoiceRequest> questionChoices;

    public QuestionApiResponse(Question question) {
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
                .setQuestionChoices(question.getQuestionChoices().stream().map(CreateChoiceRequest::new).collect(Collectors.toList()));
    }

    public QuestionApiResponse() {}

    public Long getId() {
        return id;
    }

    public QuestionApiResponse setId(Long id) {
        this.id = id;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public QuestionApiResponse setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public Long getOrderNum() {
        return orderNum;
    }

    public QuestionApiResponse setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public QuestionApiResponse setTitle(String title) {
        this.title = title;
        return this;
    }

    public Long getTime() {
        return time;
    }

    public QuestionApiResponse setTime(Long time) {
        this.time = time;
        return this;
    }

    public boolean isPoll() {
        return poll;
    }

    public QuestionApiResponse setPoll(boolean poll) {
        this.poll = poll;
        return this;
    }

    public boolean isPoints() {
        return points;
    }

    public QuestionApiResponse setPoints(boolean points) {
        this.points = points;
        return this;
    }

    public String getQuestionText() {
        return questionText;
    }

    public QuestionApiResponse setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    public String getMediaFile() {
        return mediaFile;
    }

    public QuestionApiResponse setMediaFile(String mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public String getMediaLink() {
        return mediaLink;
    }

    public QuestionApiResponse setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateChoiceRequest> getQuestionChoices() {
        return questionChoices;
    }

    public QuestionApiResponse setQuestionChoices(List<CreateChoiceRequest> questionChoices) {
        this.questionChoices = questionChoices;
        return this;
    }
}
