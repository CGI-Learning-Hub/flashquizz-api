package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.constant.FileType;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.annotation.ValidFileType;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseWrapper;
import fr.cgi.learninghub.flashquizz.model.FileMetadata;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;


public class CreateQuestionBody {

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

    @RestForm("order_num")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("order_num")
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

    @RestForm("question_text")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("question_text")
    private String questionText;

    @RestForm("media_file")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    @JsonProperty("media_file")
    @ValidFileType(acceptedTypes = {FileType.JPEG, FileType.PNG, FileType.JPG, FileType.MP4, FileType.AVI, FileType.MOV, FileType.MP3,  FileType.WAV})
    private FileUpload mediaFile;

    @RestForm("media_link")
    @PartType("text/plain")
    @JsonProperty("media_link")
    private String mediaLink;

    @RestForm("responses")
    @PartType(MediaType.APPLICATION_JSON)
    @JsonProperty("responses")
    private CreateResponseWrapper responsesWrapper;


    public String getTitle() {
        return title;
    }

    public CreateQuestionBody setTitle(String title) {
        this.title = title;
        return this;
    }

    public QuestionType getType() {
        return type;
    }

    public CreateQuestionBody setType(QuestionType type) {
        this.type = type;
        return this;
    }
    public Long getOrderNum() {
        return orderNum;
    }

    public CreateQuestionBody setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public Long getTime() {
        return time;
    }

    public CreateQuestionBody setTime(Long time) {
        this.time = time;
        return this;
    }


    public boolean isPoll() {
        return isPoll;
    }

    public CreateQuestionBody setPoll(boolean poll) {
        isPoll = poll;
        return this;
    }


    public boolean isPoints() {
        return isPoints;
    }

    public CreateQuestionBody setPoints(boolean points) {
        isPoints = points;
        return this;
    }

    public String getQuestionText() {
        return questionText;
    }

    public CreateQuestionBody setQuestionText(String questionText) {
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

    public CreateQuestionBody setMediaFile(FileUpload mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public String getMediaLink() {
        return mediaLink;
    }


    public CreateQuestionBody setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateResponseBody> getResponses() {
        return responsesWrapper.getResponses();
    }
}
