package fr.cgi.learninghub.flashquizz.model.question_response;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * This wrapper is necessary to overcome Java’s type erasure.
 * When using a List<CreateResponseBody> directly, Jackson cannot determine the generic type
 * during deserialization of multipart JSON. The wrapper provides a concrete structure.
 */
public class CreateResponseWrapper {

    @JsonProperty("responses")
    @NotNull
    private List<CreateResponseBody> responses;

    public List<CreateResponseBody> getResponses() {
        return responses;
    }

    public void setResponses(List<CreateResponseBody> responses) {
        this.responses = responses;
    }
}
