package fr.cgi.learninghub.flashquizz.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionRequest;
import fr.cgi.learninghub.flashquizz.model.question.UpdateQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Entity
@Table(name = "question")
public class Question extends PanacheEntity implements Authorizable {

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "order_num", nullable = false)
    private Long orderNum;

    @Column(name = "type", nullable = false)
    private QuestionType type;

    @Column(name = "time", nullable = false)
    private Long time;

    @Column(name = "poll", nullable = false)
    private Boolean poll;

    @Column(name = "scoreable", nullable = false)
    private Boolean scoreable;

    @Column(name = "question_text", nullable = false)
    private String questionText;

    @Column(name = "media_file")
    private String mediaFile;

    @Column(name = "media_link")
    private String mediaLink;

    @Column(name = "media_type")
    private String mediaType;

    @Column(name = "deleted_at")
    private Date deletedAt;

    @Column(name = "color_palette")
    private String colorPalette;

    @Column(name = "max_words")
    private Integer maxWords;

    @CreationTimestamp
    @Column(name = "creation_date", nullable = false)
    private Date creationDate;

    @ManyToOne
    @JoinColumn(name = "quizz_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Quizz quizz;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Choice> choices;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<GameQuestion> gameQuestions;

    public Question(CreateQuestionRequest questionBody, Quizz quizz) {
        this.title = questionBody.getTitle();
        long orderNum = questionBody.getOrderNum() != null ? questionBody.getOrderNum() : 1L;
        if (orderNum <= 0) {
            throw new IllegalArgumentException("orderNum must be greater than 0, got: " + orderNum);
        }
        this.orderNum = orderNum;
        this.type = questionBody.getType();
        this.time = questionBody.getTime();
        this.poll = questionBody.isPoll();
        this.scoreable = questionBody.isScoreable();
        this.questionText = questionBody.getQuestionText();
        this.mediaFile = questionBody.getMediaMetadata().isPresent()
                && questionBody.getMediaMetadata().get().getFileId() != null
                        ? questionBody.getMediaMetadata().get().getFileId()
                        : null;
        this.mediaLink = questionBody.getMediaLink();
        this.mediaType = questionBody.getMediaMetadata().isPresent()
                && questionBody.getMediaMetadata().get().getContentType() != null
                        ? questionBody.getMediaMetadata().get().getContentType()
                        : null;
        this.quizz = quizz;
        this.choices = questionBody.getChoices().stream()
                .map(createResponseBody -> new Choice(createResponseBody, this))
                .collect(Collectors.toList());
    }

    public Question() {
    }

    public String getTitle() {
        return title;
    }

    public Long getOrderNum() {
        return orderNum;
    }

    public QuestionType getType() {
        return type;
    }

    public Long getTime() {
        return time;
    }

    public Boolean isPoll() {
        return poll;
    }

    public Boolean isScoreable() {
        return scoreable;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getMediaLink() {
        return mediaLink;
    }

    public String getMediaFile() {
        return mediaFile;
    }

    public String getMediaType() {
        return mediaType;
    }

    public Quizz getQuizz() {
        return quizz;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public String getColorPalette() {
        return colorPalette;
    }

    public Integer getMaxWords() {
        return maxWords;
    }

    public Question setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public Question setTitle(String title) {
        this.title = title;
        return this;
    }

    public Question setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public Question setType(QuestionType type) {
        this.type = type;
        return this;
    }

    public Question setTime(Long time) {
        this.time = time;
        return this;
    }

    public Question setPoll(Boolean poll) {
        this.poll = poll;
        return this;
    }

    public Question setScoreable(Boolean scoreable) {
        this.scoreable = scoreable;
        return this;
    }

    public Question setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    public Question setMediaFile(String mediaFile) {
        this.mediaFile = mediaFile;
        return this;
    }

    public Question setMediaLink(String mediaLink) {
        this.mediaLink = mediaLink;
        return this;
    }

    public Question setMediaType(String mediaType) {
        this.mediaType = mediaType;
        return this;
    }

    public Question setQuizz(Quizz quizz) {
        this.quizz = quizz;
        return this;
    }

    public Question setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }

    public Question setColorPalette(String colorPalette) {
        this.colorPalette = colorPalette;
        return this;
    }

    public Question setMaxWords(Integer maxWords) {
        this.maxWords = maxWords;
        return this;
    }

    public Question setChoices(List<Choice> choices) {
        this.choices = choices;
        return this;
    }

    public List<Choice> getChoices() {
        return this.choices;
    }

    public List<GameQuestion> getGameQuestions() {
        return this.gameQuestions;
    }

    public Long getId() {
        return this.id;
    }

    public String getAuthorId() {
        return this.getQuizz().getAuthorId();
    }

    public Question update(UpdateQuestionRequest updateQuestionRequest) {
        updateQuestionRequest.getTitle().ifPresent(this::setTitle);
        updateQuestionRequest.getType().ifPresent(this::setType);
        updateQuestionRequest.getTime().ifPresent(this::setTime);
        updateQuestionRequest.isPoll().ifPresent(this::setPoll);
        updateQuestionRequest.isScoreable().ifPresent(this::setScoreable);
        updateQuestionRequest.getQuestionText().ifPresent(this::setQuestionText);
        updateQuestionRequest.isDeleteMedia()
                .ifPresent(isDeleteMedia -> {
                    if (isDeleteMedia) {
                        this.setMediaFile(null);
                        this.setMediaType(null);
                    }
                });
        updateQuestionRequest.getMediaMetadata()
                .filter(mediaMetadata -> mediaMetadata.getFileId() != null)
                .ifPresent(mediaMetadata -> {
                    this.setMediaFile(mediaMetadata.getFileId());
                    this.setMediaType(mediaMetadata.getContentType());
                });
        updateQuestionRequest.getExistingMedia().ifPresent(this::setMediaFile);
        updateQuestionRequest.getMediaType().ifPresent(this::setMediaType);
        updateQuestionRequest.getMediaLink().ifPresent(this::setMediaLink);
        updateQuestionRequest.getColorPalette().ifPresent(this::setColorPalette);
        updateQuestionRequest.getMaxWords().ifPresent(this::setMaxWords);
        Optional.ofNullable(updateQuestionRequest.getChoices())
                .ifPresent(choices -> {
                    this.choices.clear();
                    this.choices.addAll(choices.stream()
                            .map(createResponseBody -> new Choice(createResponseBody, this))
                            .toList());
                });
        return this;
    }

    public Question duplicate(Quizz newQuizz) {
        Question newQuestion = new Question();

        newQuestion.setTitle(this.title)
                .setOrderNum(this.orderNum != null && this.orderNum > 0 ? this.orderNum : 1L)
                .setType(this.type)
                .setTime(this.time)
                .setPoll(this.poll)
                .setScoreable(this.scoreable)
                .setQuestionText(this.questionText)
                .setMediaFile(this.mediaFile)
                .setMediaLink(this.mediaLink)
                .setMediaType(this.mediaType)
                .setQuizz(newQuizz)
                .setDeletedAt(null);

        if (this.choices != null && !this.choices.isEmpty()) {
            newQuestion.choices = this.choices.stream()
                    .map(originalChoice -> {
                        Choice newChoice = new Choice();
                        newChoice.setTitle(originalChoice.getTitle());
                        newChoice.setIsCorrect(originalChoice.isCorrect());

                        newChoice.setQuestion(newQuestion);

                        return newChoice;
                    })
                    .collect(Collectors.toList());
        }

        return newQuestion;
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add(Field.ID, this.getId())
                .add(Field.TITLE, this.getTitle() != null ? this.getTitle() : "")
                .add(Field.TIME, this.getTime() != null ? this.getTime() : 0L)
                .add(Field.POLL, this.isPoll() != null ? this.isPoll() : false)
                .add(Field.SCOREABLE, this.isScoreable() != null ? this.isScoreable() : false)
                .add(Field.QUESTION_TEXT, this.getQuestionText() != null ? this.getQuestionText() : "")
                .add(Field.ORDER_NUM, this.getOrderNum() != null ? this.getOrderNum() : 0L);

        if (this.getMediaFile() != null) {
            builder.add(Field.MEDIA_FILE, this.getMediaFile());
        }
        if (this.getMediaLink() != null) {
            builder.add(Field.MEDIA_LINK, this.getMediaLink());
        }
        if (this.getMediaType() != null) {
            builder.add(Field.MEDIA_TYPE, this.getMediaType());
        }
        if (this.getType() != null) {
            builder.add(Field.TYPE, this.getType().name());
        }
        if (this.getChoices() != null && !this.getChoices().isEmpty()) {
            JsonArrayBuilder arrayBuilder = Json.createArrayBuilder();
            this.getChoices().forEach(choice -> arrayBuilder.add(choice.toJsonObjectBuilder()));
            builder.add(Field.CHOICES, arrayBuilder);
        }
        if (this.getColorPalette() != null) {
            builder.add(Field.COLOR_PALETTE, this.getColorPalette());
        }
        if (this.getMaxWords() != null) {
            builder.add(Field.MAX_WORDS, this.getMaxWords());
        }

        return builder;
    }
}
