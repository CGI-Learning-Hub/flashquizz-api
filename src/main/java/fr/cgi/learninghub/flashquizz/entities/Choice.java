package fr.cgi.learninghub.flashquizz.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cgi.learninghub.flashquizz.model.choice.UpdateChoiceRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "choice")
public class Choice extends PanacheEntity implements Authorizable{

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Question question;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    @ManyToMany
    @JoinTable(
    name = "game_response_choice",
    joinColumns = @JoinColumn(name = "choice_id"),
    inverseJoinColumns = @JoinColumn(name = "game_response_id")
    )
    @JsonIgnore
    private List<GameResponse> responses = new ArrayList<>();

    public Choice(CreateChoiceRequest createChoiceRequest, Question question){
        this.setQuestion(question)
                .setTitle(createChoiceRequest.getTitle())
                .setIsCorrect(createChoiceRequest.isCorrect());
    }

    public Choice() {    }

    public Choice(String title, boolean isCorrect) {
        this.title = title;
        this.isCorrect = isCorrect;
    }


    public Long getId() {
        return id;
    }

    public Question getQuestion() {
        return question;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public Choice setQuestion(Question question) {
        this.question = question;
        return this;
    }

    public Choice setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
        return this;
    }

    public Choice setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getAuthorId(){
        return this.getQuestion().getAuthorId();
    }

    public Choice update(UpdateChoiceRequest updateChoiceRequest) {
        Optional.ofNullable(updateChoiceRequest.getTitle()).ifPresent(this::setTitle);
        Optional.ofNullable(updateChoiceRequest.isCorrect()).ifPresent(this::setIsCorrect);
        return this;
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        return toJsonObjectBuilder(false);
    }

    public JsonObjectBuilder toJsonObjectBuilder(Boolean includeIsCorrect) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
            .add(Field.ID, this.getId())
            .add(Field.TITLE, this.getTitle() != null ? this.getTitle() : "");

        if (includeIsCorrect) {
            builder.add(Field.IS_CORRECT, this.isCorrect());
        }

        return builder;
    }

}
