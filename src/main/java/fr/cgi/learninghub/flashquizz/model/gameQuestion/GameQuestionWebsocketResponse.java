package fr.cgi.learninghub.flashquizz.model.gameQuestion;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.GameQuestion;
import fr.cgi.learninghub.flashquizz.entities.Question;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Represents the API response payload for general game questions operations, delivering the game question data to the client.")
public class GameQuestionWebsocketResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("beginDate")
    private Instant beginDate;

    @JsonProperty("question")
    private Question question;

    public GameQuestionWebsocketResponse(GameQuestion gameQuestion) {
        this.setId(gameQuestion.getId())
          .setBeginDate(gameQuestion.getBeginDate())
          .setQuestion(gameQuestion.getQuestion());
    }

    public Long getId() {
        return id;
    }

    public GameQuestionWebsocketResponse setId(Long id) {
        this.id = id;
        return this;
    }

    public Instant getBeginDate() {
        return beginDate;
    }

    public GameQuestionWebsocketResponse setBeginDate(Instant beginDate) {
        this.beginDate = beginDate;
        return this;
    }

    public Question getQuestion() {
        return question;
    }

    public GameQuestionWebsocketResponse setQuestion(@NotNull Question question) {
        this.question = question;
        return this;
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        JsonObjectBuilder builder = Json.createObjectBuilder();

        if (this.getBeginDate() != null) {
            builder.add(Field.BEGIN_DATE, this.getBeginDate().toString());
        }

        if (this.getQuestion() != null) {
            builder.add(Field.QUESTION, this.getQuestion().toJsonObjectBuilder());
        }

        return builder;
    }
}



