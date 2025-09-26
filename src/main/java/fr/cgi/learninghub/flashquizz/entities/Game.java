package fr.cgi.learninghub.flashquizz.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.enums.GameStatus;
import fr.cgi.learninghub.flashquizz.model.game.UpdateGameRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "game")
public class Game extends PanacheEntity implements Authorizable {
    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "started_date")
    private Date startedDate;

    @Column(name = "finished_date")
    private Date finishedDate;

    @Column(name = "question_order", nullable = false)
    private Long questionOrder;

    @CreationTimestamp
    @Column(name = "created_date", nullable = false)
    private Date createdDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private GameStatus status;

    @ManyToOne
    @JoinColumn(name = "quizz_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Quizz quizz;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<GameQuestion> gameQuestions;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<GameUser> gameUsers;

    public Game(Quizz quizz) {
        this.quizz = quizz;
        this.questionOrder = 1L;
        this.status = GameStatus.WAITING;
    }

    public Game(Quizz quizz, String code) {
        this.quizz = quizz;
        this.code = code;
        this.questionOrder = 1L;
        this.status = GameStatus.WAITING;
    }

    public Game(Quizz quizz, String code, Long questionOrder) {
        this.quizz = quizz;
        this.code = code;
        this.questionOrder = questionOrder;
        this.status = GameStatus.WAITING;
    }

    public Game(Quizz quizz, String code, Long questionOrder, GameStatus status) {
        this.quizz = quizz;
        this.code = code;
        this.questionOrder = questionOrder;
        this.status = status;
    }

    public Game() {}

    public String getCode() {
        return code;
    }

    public Game setCode(String code) {
        this.code = code;
        return this;
    }

    public Date getStartedDate() {
        return startedDate;
    }

    public Game setStartedDate(Date startedDate) {
        this.startedDate = startedDate;
        return this;
    }

    public Date getFinishedDate() {
        return finishedDate;
    }

    public Game setFinishedDate(Date finishedDate) {
        this.finishedDate = finishedDate;
        return this;
    }

    public Long getQuestionOrder() {
        return questionOrder;
    }

    public Game setQuestionOrder(Long questionOrder) {
        this.questionOrder = questionOrder;
        return this;
    }

    public Game setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
        return this;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public Quizz getQuizz() {
        return quizz;
    }

    public Game setQuizz(Quizz quizz) {
        this.quizz = quizz;
        return this;
    }

    public List<GameQuestion> getGameQuestions() {
        return gameQuestions;
    }

    public Game setGameQuestions(List<GameQuestion> gameQuestions) {
        this.gameQuestions = gameQuestions;
        return this;
    }

    public List<GameUser> getGameUsers() {
        return gameUsers;
    }

    public Game setGameUsers(List<GameUser> gameUsers) {
        this.gameUsers = gameUsers;
        return this;
    }

    @Override
    public String getAuthorId() {
        return this.quizz.getAuthorId();
    }

    public Long getId() {
        return this.id;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Game setStatus(GameStatus status) {
        this.status = status;
        return this;
    }

    public Game update(UpdateGameRequest updateGameRequest) {
        Optional.ofNullable(updateGameRequest.getStartedDate()).orElse(Optional.empty()).ifPresent(this::setStartedDate);
        Optional.ofNullable(updateGameRequest.getFinishedDate()).orElse(Optional.empty()).ifPresent(this::setFinishedDate);
        Optional.ofNullable(updateGameRequest.getQuestionOrder()).orElse(Optional.empty()).ifPresent(this::setQuestionOrder);
        Optional.ofNullable(updateGameRequest.getStatus()).orElse(Optional.empty()).ifPresent(this::setStatus);
        return this;
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        return Json.createObjectBuilder()
            .add(Field.ID, this.getId())
            .add(Field.CODE, this.getCode())
            .add(Field.QUESTION_ORDER, this.getQuestionOrder())
            .add(Field.STATUS, this.getStatus().name())
            .add(Field.CREATED_DATE, Optional.ofNullable(this.getCreatedDate()).map(Date::getTime).orElse(null))
            .add(Field.STARTED_DATE, Optional.ofNullable(this.getStartedDate()).map(Date::getTime).orElse(null))
            .add(Field.FINISHED_DATE, Optional.ofNullable(this.getFinishedDate()).map(Date::getTime).orElse(null))
            .add(Field.QUIZZ_ID, this.getQuizz().getId());
    }
}
