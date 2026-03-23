package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.constant.Field;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "game_response")
public class GameResponse extends PanacheEntity implements Authorizable {

    @ManyToOne
    @JoinColumn(name = "game_question_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GameQuestion gameQuestion;

    @ManyToOne
    @JoinColumn(name = "game_user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private GameUser gameUser;

    @ManyToMany
    @JoinTable(
      name = "game_response_choice",
      joinColumns = @JoinColumn(name = "game_response_id"),
      inverseJoinColumns = @JoinColumn(name = "choice_id")
    )
    private List<Choice> choices = new ArrayList<>();

    @Column(name = "response_time", nullable = false)
    private Instant responseTime;

    @Column(name = "points", nullable = false)
    private Integer points = 0;

    @Column(name = "word_cloud_answer")
    private String wordCloudAnswer;

    public GameResponse() {}

    public GameResponse(GameQuestion gameQuestion, GameUser gameUser, List<Choice> choices, Integer points) {
      this.gameQuestion = gameQuestion;
      this.gameUser = gameUser;
      this.choices = choices;
      this.responseTime = Instant.now();
      this.points = points;
    }

    public GameResponse(GameQuestion gameQuestion, GameUser gameUser, List<Choice> choices, Integer points, Instant responseTime) {
      this.gameQuestion = gameQuestion;
      this.gameUser = gameUser;
      this.choices = choices;
      this.responseTime = responseTime;
      this.points = points;
    }

    public GameQuestion getGameQuestion() {
        return gameQuestion;
    }

    public GameResponse setGameQuestion(GameQuestion gameQuestion) {
        this.gameQuestion = gameQuestion;
        return this;
    }

    public GameUser getGameUser() {
        return gameUser;
    }

    public GameResponse setGameUser(GameUser gameUser) {
        this.gameUser = gameUser;
        return this;
    }

    public List<Choice> getChoices() {
      return choices;
    }

    public GameResponse setChoices(List<Choice> choices) {
      this.choices = choices;
      return this;
    }

    public Instant getResponseTime() { 
        return responseTime; 
    }

    public GameResponse setResponseTime(Instant responseTime) { 
        this.responseTime = responseTime; 
        return this; 
    }

    public Integer getPoints() { 
        return points; 
    }

    public GameResponse setPoints(Integer points) { 
        this.points = points; 
        return this; 
    }

    public String getWordCloudAnswer() {
        return wordCloudAnswer;
    }

    public GameResponse setWordCloudAnswer(String wordCloudAnswer) {
        this.wordCloudAnswer = wordCloudAnswer;
        return this;
    }

    public Long getId() {
        return id;
    }

    @Override
    public String getAuthorId() {
        return gameQuestion.getAuthorId();
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        var arr = Json.createArrayBuilder();
        this.getChoices().forEach(choice -> arr.add(choice.toJsonObjectBuilder()));

        return Json.createObjectBuilder()
            .add(Field.ID, this.getId())
            .add(Field.GAME_USER, this.getGameUser().toJsonObjectBuilder())
            .add(Field.GAME_QUESTION, this.getGameQuestion().toJsonObjectBuilder())
            .add(Field.CHOICES, arr)
            .add(Field.RESPONSE_TIME, this.getResponseTime().toEpochMilli())
            .add(Field.POINTS, this.getPoints())
            .add(Field.WORD_CLOUD_ANSWER, this.wordCloudAnswer != null ? this.wordCloudAnswer : "");
    }
}
