package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.constant.FileType;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.annotation.ValidFileType;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceListWrapper;
import fr.cgi.learninghub.flashquizz.model.FileMetadata;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.Collections;
import java.util.List;

@Schema(description="Represents the request payload for creating a new question, including all required attributes for its creation.")
public class CreateQuestionRequest {

//  @JsonProperty are used for documentation purpose

    @RestForm("title")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("title")
    private String title;

    @RestForm("type")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("type")
    private QuestionType type;

    @RestForm("orderNum")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("orderNum")
    private Long orderNum;

    @RestForm("time")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("time")
    private Long time;

    @RestForm("poll")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("poll")
    private boolean isPoll;

    @RestForm("points")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("points")
    private boolean isPoints;

    @RestForm("questionText")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("questionText")
    private String questionText;

    @RestForm("mediaFile")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    @JsonProperty("mediaFile")
    @ValidFileType(acceptedTypes = {FileType.WEBP, FileType.JPEG, FileType.PNG, FileType.JPG, FileType.MP4, FileType.GIF, FileType.AVI, FileType.MOV, FileType.MP3,  FileType.WAV, FileType.MPEG})
    private FileUpload mediaFile;

    @RestForm("mediaLink")
    @PartType("text/plain")
    @JsonProperty("mediaLink")
    private String mediaLink;

    @RestForm("choices")
    @PartType(MediaType.APPLICATION_JSON)
    @JsonProperty("choices")
    private CreateChoiceListWrapper choicesWrapper;


    public String getTitle() {
        return title;
    }

    public CreateQuestionRequest setTitle(String title) {
        this.title = title;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public CreateQuestionRequest setType(QuestionType type) {
        this.type = type;
        return this;
    }
    public Long getOrderNum() {
        return orderNum;
    }

    public CreateQuestionRequest setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public Long getTime() {
        return time;
    }

    public CreateQuestionRequest setTime(Long time) {
        this.time = time;
        return this;
    }


    public boolean isPoll() {
        return isPoll;
    }

    public CreateQuestionRequest setPoll(boolean poll) {
        isPoll = poll;
        return this;
    }


    public boolean isPoints() {
        return isPoints;
    }

    public CreateQuestionRequest setPoints(boolean points) {
        isPoints = points;
        return this;
    }

    public String getQuestionText() {
        return questionText;
    }

    public CreateQuestionRequest setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    public FileUpload getMediaFile() {
        return mediaFile;
    }

    @JsonIgnore
    public FileMetadata getMediaMetadata(){
        return new FileMetadata(mediaFile);
    }

    public CreateQuestionRequest setMediaFile(FileUpload mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public String getMediaLink() {
        return mediaLink;
    }


    public CreateQuestionRequest setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateChoiceRequest> getChoices() {
        return this.choicesWrapper == null ? Collections.emptyList() : choicesWrapper.getChoices();
    }
}
