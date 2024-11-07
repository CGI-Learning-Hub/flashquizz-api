package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class UpdateGameUserBody {

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("color")
    @NotNull
    private String color;

    @JsonProperty("points")
    @NotNull
    private Long points;

    public @NotNull String getUsername() {
        return username;
    }

    public UpdateGameUserBody setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getColor() {
        return color;
    }

    public UpdateGameUserBody setColor(@NotNull String color) {
        this.color = color;
        return this;
    }

    public @NotNull Long getPoints() {
        return points;
    }

    public UpdateGameUserBody setPoints(@NotNull Long points) {
        this.points = points;
        return this;
    }
}
