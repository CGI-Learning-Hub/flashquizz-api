package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class CreateGameUserBody {

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("color")
    @NotNull
    private String color;

    public @NotNull String getUsername() {
        return username;
    }

    public CreateGameUserBody setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getColor() {
        return color;
    }

    public CreateGameUserBody setColor(@NotNull String color) {
        this.color = color;
        return this;
    }
}
