package fr.cgi.learninghub.flashquizz.model.choice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description ="Represents the response payload for a single choice, detailing the necessary attributes for the operation.")
public class ChoiceApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("isCorrect")
    @NotNull
    private boolean isCorrect;

    public ChoiceApiResponse(Choice choice) {
        this.id = choice.getId();
        this.title = choice.getTitle();
        this.isCorrect = choice.isCorrect();
    }

    public ChoiceApiResponse() {}

    public Long getId() {
        return id;
    }

    public  String getTitle() {
        return title;
    }

    public ChoiceApiResponse setTitle(String title) {
        this.title = title;
        return this;
    }

    @JsonIgnore
    public boolean isCorrect() {
        return isCorrect;
    }

    public ChoiceApiResponse setCorrect(boolean correct) {
        isCorrect = correct;
        return this;
    }
}
