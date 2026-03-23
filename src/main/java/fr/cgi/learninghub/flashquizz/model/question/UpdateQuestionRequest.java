package fr.cgi.learninghub.flashquizz.model.question;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.annotation.ValidFileType;
import fr.cgi.learninghub.flashquizz.constant.FileType;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.FileMetadata;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceListWrapper;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.util.List;
import java.util.Optional;

@Schema(description="Represents the request payload for updating an existing question, capturing the fields necessary for modifications.")
public class UpdateQuestionRequest {

    @RestForm("title")
    @PartType("text/plain")
    @JsonProperty("title")
    private Optional<String> title;

    @RestForm("type")
    @PartType("text/plain")
    @JsonProperty("type")
    private Optional<QuestionType> type;

    @RestForm("orderNum")
    @PartType("text/plain")
    @JsonProperty("orderNum")
    private Optional<Long> orderNum;

    @RestForm("time")
    @PartType("text/plain")
    @JsonProperty("time")
    private Optional<Long> time;

    @RestForm("poll")
    @PartType("text/plain")
    @JsonProperty("poll")
    private Optional<Boolean> poll;

    @RestForm("scoreable")
    @PartType("text/plain")
    @JsonProperty("scoreable")
    private Optional<Boolean> scoreable;

    @RestForm("questionText")
    @PartType("text/plain")
    @JsonProperty("questionText")
    private Optional<String> questionText;

    @RestForm("mediaFile")
    @PartType(MediaType.APPLICATION_OCTET_STREAM)
    @JsonProperty("mediaFile")
    @ValidFileType(acceptedTypes = {FileType.WEBP, FileType.JPEG, FileType.PNG, FileType.JPG, FileType.GIF, FileType.MP4, FileType.AVI, FileType.MOV, FileType.MP3,  FileType.WAV, FileType.MPEG})
    private Optional<FileUpload> mediaFile;

    @RestForm("existingMedia")
    @PartType("text/plain")
    @JsonProperty("existingMedia")
    private Optional<String> existingMedia;

    @RestForm("mediaType")
    @PartType("text/plain")
    @JsonProperty("mediaType")
    private Optional<String> mediaType;

    @RestForm("deleteMedia")
    @PartType("text/plain")
    @JsonProperty("deleteMedia")
    private Optional<Boolean> deleteMedia;

    @RestForm("mediaLink")
    @PartType("text/plain")
    @JsonProperty("mediaLink")
    private Optional<String> mediaLink;

    @RestForm("choices")
    @PartType(MediaType.APPLICATION_JSON)
    @JsonProperty("choices")
    private CreateChoiceListWrapper choicesWrapper;

    @RestForm("colorPalette")
    @PartType("text/plain")
    @JsonProperty("colorPalette")
    private Optional<String> colorPalette;

    @RestForm("maxWords")
    @PartType("text/plain")
    @JsonProperty("maxWords")
    private Optional<Integer> maxWords;

    public UpdateQuestionRequest() {}

    public Optional<QuestionType> getType() {
        return type;
    }

    public UpdateQuestionRequest setType(QuestionType type) {
        this.type = Optional.ofNullable(type);
        return this;
    }

    public Optional<String> getTitle() {
        return title;
    }

    public UpdateQuestionRequest setTitle(Optional<String> title) {
        this.title = title;
        return this;
    }

    public Optional<Long> getTime() {
        return time;
    }

    public UpdateQuestionRequest setTime(Optional<Long> time) {
        this.time = time;
        return this;
    }

    public Optional<Boolean> isPoll() {
        return poll;
    }

    public UpdateQuestionRequest setPoll(Optional<Boolean> poll) {
        this.poll = poll;
        return this;
    }

    public Optional<Boolean> isScoreable() {
        return scoreable;
    }

    public UpdateQuestionRequest setScoreable(Optional<Boolean> scoreable) {
        this.scoreable = scoreable;
        return this;
    }

    public Optional<String> getQuestionText() {
        return questionText;
    }

    public UpdateQuestionRequest setQuestionText(Optional<String> questionText) {
        this.questionText = questionText;
        return this;
    }

    @JsonIgnore
    public Optional<FileMetadata> getMediaMetadata(){
        return mediaFile.map(FileMetadata::new);
    }

    public Optional<FileUpload> getMediaFile() {
        return mediaFile;
    }

    public UpdateQuestionRequest setMediaFile(Optional<FileUpload> mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public Optional<Boolean> isDeleteMedia() {
        return deleteMedia;
    }

    public UpdateQuestionRequest setDeleteMedia(Optional<Boolean> deleteMedia) {
        this.deleteMedia = deleteMedia;
        return this;
    }

    public Optional<String> getExistingMedia() {
        return existingMedia;
    }

    public UpdateQuestionRequest setExistingMedia(Optional<String> existingMedia) {
        this.existingMedia = existingMedia;
        return this;
    }

    public Optional<String> getMediaType() {
        return mediaType;
    }

    public UpdateQuestionRequest setMediaType(Optional<String> mediaType) {
        this.mediaType = mediaType;
        return this;
    }

    public Optional<String> getMediaLink() {
        return mediaLink;
    }

    public UpdateQuestionRequest setMediaLink(Optional<String> mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public List<CreateChoiceRequest> getChoices() {
        return this.choicesWrapper == null ? null : choicesWrapper.getChoices();
    }

    public Optional<String> getColorPalette() {
        return colorPalette;
    }

    public UpdateQuestionRequest setColorPalette(Optional<String> colorPalette) {
        this.colorPalette = colorPalette;
        return this;
    }

    public Optional<Integer> getMaxWords() {
        return maxWords;
    }

    public UpdateQuestionRequest setMaxWords(Optional<Integer> maxWords) {
        this.maxWords = maxWords;
        return this;
    }
}
