package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class CreateResponseBody {

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("is_correct")
    @NotNull
    private boolean isCorrect;

    public @NotNull String getTitle() {
        return title;
    }

    public CreateResponseBody setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    @NotNull
    public boolean isCorrect() {
        return isCorrect;
    }

    public CreateResponseBody setCorrect(@NotNull boolean correct) {
        isCorrect = correct;
        return this;
    }
}
