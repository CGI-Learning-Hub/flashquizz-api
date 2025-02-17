package fr.cgi.learninghub.flashquizz.model.choice;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * This wrapper is necessary to overcome Java’s type erasure.
 * When using a List<CreateChoiceRequest> directly, Jackson cannot determine the generic type
 * during deserialization of multipart JSON. The wrapper provides a concrete structure.
 */
public class CreateChoiceListWrapper {

    @JsonProperty("choices")
    @NotNull
    private List<CreateChoiceRequest> choices;

    public List<CreateChoiceRequest> getChoices() {
        return choices;
    }

    public void setChoices(List<CreateChoiceRequest> choices) {
        this.choices = choices;
    }
}
