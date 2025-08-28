package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.model.gameQuestion.UpdateGameQuestionRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "game_question")
public class GameQuestion extends PanacheEntity implements Authorizable {
    @Column(name = "begin_date")
    private Instant beginDate;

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

    @OneToMany(mappedBy = "gameQuestion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameResponse> responses = new ArrayList<>();

    public GameQuestion(Game game, Question question) {
        this.game = game;
        this.question = question;
        this.orderNum = question.getOrderNum();
    }

    public GameQuestion() {}

    public Instant getBeginDate() { 
        return beginDate;
    }

    public GameQuestion setBeginDate(Instant beginDate) {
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

    public JsonObjectBuilder toJsonObjectBuilder() {
        JsonArrayBuilder arr = Json.createArrayBuilder();
        Optional.ofNullable(responses).orElseGet(List::of)
            .forEach(r -> arr.add(r.toJsonObjectBuilder()));
        return Json.createObjectBuilder()
            .add(Field.ID, this.getId())
            .add(Field.GAME, this.getGame().toJsonObjectBuilder())
            .add(Field.QUESTION, this.getQuestion().toJsonObjectBuilder())
            .add(Field.BEGIN_DATE, Optional.ofNullable(this.getBeginDate()).map(Instant::toEpochMilli).orElse(null))
            .add(Field.ORDER_NUM, this.getOrderNum())
            .add(Field.RESPONSES, arr);
    }
}
