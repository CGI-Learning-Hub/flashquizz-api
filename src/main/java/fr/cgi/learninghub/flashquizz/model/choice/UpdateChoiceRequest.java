package fr.cgi.learninghub.flashquizz.model.choice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.Choice;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description ="Represents the request payload for update a single choice, detailing the necessary attributes for the operation.")
public class UpdateChoiceRequest {

    @JsonProperty("title")
    private String title;

    @JsonProperty("isCorrect")
    private Boolean isCorrect;

    public UpdateChoiceRequest(Choice choice) {
        this.title = choice.getTitle();
        this.isCorrect = choice.isCorrect();
    }

    public UpdateChoiceRequest() {}

    public String getTitle() {
        return title;
    }

    public UpdateChoiceRequest setTitle(String title) {
        this.title = title;
        return this;
    }

    @JsonIgnore
    public Boolean isCorrect() {
        return isCorrect;
    }

    public UpdateChoiceRequest setCorrect(Boolean correct) {
        isCorrect = correct;
        return this;
    }
}
