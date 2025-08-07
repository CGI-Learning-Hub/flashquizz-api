package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.constant.Field;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.ArrayList;
import java.util.Date;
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
    @Temporal(TemporalType.TIMESTAMP)
    private Date responseTime;

    public GameResponse() {}

    public GameResponse(GameQuestion gameQuestion, GameUser gameUser, List<Choice> choices) {
      this.gameQuestion = gameQuestion;
      this.gameUser = gameUser;
      this.choices = choices;
      this.responseTime = new Date();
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

    public Date getResponseTime() {
        return responseTime;
    }

    public GameResponse setResponseTime(Date responseTime) {
        this.responseTime = responseTime;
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
            .add(Field.RESPONSE_TIME, this.getResponseTime().getTime());
    }
}
