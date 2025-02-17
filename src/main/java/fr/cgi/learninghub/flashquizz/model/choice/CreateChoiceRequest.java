package fr.cgi.learninghub.flashquizz.model.choice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description ="Represents the request payload for creating a single choice, detailing the necessary attributes for the operation.")
public class CreateChoiceRequest {

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("isCorrect")
    @NotNull
    private boolean isCorrect;

    public CreateChoiceRequest(Choice choice) {
        this.title = choice.getTitle();
        this.isCorrect = choice.isCorrect();
    }

    public CreateChoiceRequest() {}

    public  String getTitle() {
        return title;
    }

    public CreateChoiceRequest setTitle(String title) {
        this.title = title;
        return this;
    }
    @JsonIgnore
    public boolean isCorrect() {
        return isCorrect;
    }

    public CreateChoiceRequest setCorrect(boolean correct) {
        isCorrect = correct;
        return this;
    }
}
