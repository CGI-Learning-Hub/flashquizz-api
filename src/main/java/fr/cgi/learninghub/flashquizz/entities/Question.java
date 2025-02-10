package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.enums.QuestionType;
import fr.cgi.learninghub.flashquizz.model.question.CreateQuestionBody;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.List;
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

    @Column(name = "points", nullable = false)
    private Boolean points;

    @Column(name = "question_text", nullable = false)
    private String questionText;

    @Column(name = "media_file")
    private String mediaFile;

    @Column(name = "media_link")
    private String mediaLink;

    @ManyToOne
    @JoinColumn(name = "quizz_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Quizz quizz;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<QuestionResponse> questionResponses;

    public Question(CreateQuestionBody questionBody, Quizz quizz) {
        this.title = questionBody.getTitle();
        this.orderNum = questionBody.getOrderNum();
        this.type = questionBody.getType();
        this.time = questionBody.getTime();
        this.poll = questionBody.isPoll();
        this.points = questionBody.isPoints();
        this.questionText = questionBody.getQuestionText();
        this.mediaFile = questionBody.getMediaMetadata() != null && questionBody.getMediaMetadata().getFileId() != null
            ? questionBody.getMediaMetadata().getFileId() : null;
        this.mediaLink = questionBody.getMediaLink();
        this.quizz = quizz;
        this.questionResponses = questionBody.getResponses().stream()
                .map(createResponseBody -> new QuestionResponse(createResponseBody, this))
                .collect(Collectors.toList());
    }

    public Question() {}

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

    public Boolean isPoints() {
        return points;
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

    public Quizz getQuizz() {
        return quizz;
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

    public Question setIsPoll(Boolean poll) {
        this.poll = poll;
        return this;
    }

    public Question setIsPoints(Boolean points) {
        this.points = points;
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

    public Question setQuizz(Quizz quizz) {
        this.quizz = quizz;
        return this;
    }

    public List<QuestionResponse> getQuestionResponses(){
        return this.questionResponses;
    }

    public Long getId() {
        return this.id;
    }

    public String getAuthorId(){
        return this.quizz.getAuthorId();
    }
}
