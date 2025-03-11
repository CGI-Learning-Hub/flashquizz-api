package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.annotation.ValidFileType;
import fr.cgi.learninghub.flashquizz.constant.FileType;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.FileMetadata;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceListWrapper;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.Collections;
import java.util.List;

@Schema(description="Represents the request payload for updating an existing question, capturing the fields necessary for modifications.")
public class UpdateQuestionRequest {

    @RestForm("title")
    @PartType("text/plain")
    @JsonProperty("title")
    private String title;

    @RestForm("type")
    @PartType("text/plain")
    @JsonProperty("type")
    private QuestionType type;

    @RestForm("orderNum")
    @PartType("text/plain")
    @JsonProperty("orderNum")
    private Long orderNum;

    @RestForm("time")
    @PartType("text/plain")
    @JsonProperty("time")
    private Long time;

    @RestForm("poll")
    @PartType("text/plain")
    @JsonProperty("poll")
    private boolean poll;

    @RestForm("points")
    @PartType("text/plain")
    @JsonProperty("points")
    private boolean points;

    @RestForm("questionText")
    @PartType("text/plain")
    @JsonProperty("questionText")
    private String questionText;

    @RestForm("mediaFile")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    @JsonProperty("mediaFile")
    @ValidFileType(acceptedTypes = {FileType.WEBP, FileType.JPEG, FileType.PNG, FileType.JPG, FileType.GIF, FileType.MP4, FileType.AVI, FileType.MOV, FileType.MP3,  FileType.WAV, FileType.MPEG})
    private FileUpload mediaFile;

    @RestForm("deleteMediaFile")
    @PartType("text/plain")
    @JsonProperty("deleteMediaFile")
    @DefaultValue("false")
    private boolean deleteMediaFile;

    @RestForm("mediaLink")
    @PartType("text/plain")
    @JsonProperty("mediaLink")
    private String mediaLink;

    @RestForm("choices")
    @PartType(MediaType.APPLICATION_JSON)
    @JsonProperty("choices")
    private CreateChoiceListWrapper choicesWrapper;

    public UpdateQuestionRequest() {}

    public QuestionType getType() {
        return type;
    }

    public UpdateQuestionRequest setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public Long getOrderNum() {
        return orderNum;
    }

    public UpdateQuestionRequest setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public UpdateQuestionRequest setTitle(String title) {
        this.title = title;
        return this;
    }

    public Long getTime() {
        return time;
    }

    public UpdateQuestionRequest setTime(Long time) {
        this.time = time;
        return this;
    }

    public Boolean isPoll() {
        return poll;
    }

    public UpdateQuestionRequest setPoll(Boolean poll) {
        this.poll = poll;
        return this;
    }

    public Boolean isPoints() {
        return points;
    }

    public UpdateQuestionRequest setPoints(Boolean points) {
        this.points = points;
        return this;
    }

    public String getQuestionText() {
        return questionText;
    }

    public UpdateQuestionRequest setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    @JsonIgnore
    public FileMetadata getMediaMetadata(){
        return new FileMetadata(mediaFile);
    }

    public FileUpload getMediaFile() {
        return mediaFile;
    }

    public UpdateQuestionRequest setMediaFile(FileUpload mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public String getMediaLink() {
        return mediaLink;
    }

    public UpdateQuestionRequest setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateChoiceRequest> getChoices() {
        return this.choicesWrapper == null ? null : choicesWrapper.getChoices();
    }

    public boolean isDeleteMediaFile() {
        return deleteMediaFile;
    }

    public UpdateQuestionRequest setDeleteMediaFile(boolean deleteMediaFile) {
        this.deleteMediaFile = deleteMediaFile;
        return this;
    }
}
