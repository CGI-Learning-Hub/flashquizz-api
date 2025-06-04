package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.model.gameQuestion.UpdateGameQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;
import java.util.Optional;

@Entity
@Table(name = "game_question")
public class GameQuestion extends PanacheEntity implements Authorizable {
    @Column(name = "begin_date")
    private Date beginDate;

    @Column(name = "order_num")
    private Long orderNum;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Game game;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Question question;

    public GameQuestion(Game game, Question question) {
        this.game = game;
        this.question = question;
        this.orderNum = question.getOrderNum();
    }

    public GameQuestion() {}

    public Date getBeginDate() {
        return beginDate;
    }

    public GameQuestion setBeginDate(Date beginDate) {
        this.beginDate = beginDate;
        return this;
    }

    public Long getOrderNum() {
        return orderNum;
    }

    public GameQuestion setOrderNum(Long orderNum) {
        this.orderNum = orderNum;
        return this;
    }

    public Game getGame() {
        return game;
    }

    public GameQuestion setGame(Game game) {
        this.game = game;
        return this;
    }

    public Question getQuestion() {
        return question;
    }

    public GameQuestion setQuestion(Question question) {
        this.question = question;
        return this;
    }

    public Long getId() {
        return this.id;
    }

    @Override
    public String getAuthorId() {
        return this.getGame().getQuizz().getAuthorId();
    }

    public GameQuestion update(UpdateGameQuestionRequest updateGameQuestionRequest) {
        Optional.ofNullable(updateGameQuestionRequest.getBeginDate()).orElse(Optional.empty()).ifPresent(this::setBeginDate);
        Optional.ofNullable(updateGameQuestionRequest.getOrderNum()).orElse(Optional.empty()).ifPresent(this::setOrderNum);
        return this;
    }
}
