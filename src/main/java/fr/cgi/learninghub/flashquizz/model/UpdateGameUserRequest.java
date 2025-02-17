package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents the request payload for updating a user's information within a game context, capturing the necessary update fields.")
public class UpdateGameUserRequest {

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

    public UpdateGameUserRequest setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getColor() {
        return color;
    }

    public UpdateGameUserRequest setColor(@NotNull String color) {
        this.color = color;
        return this;
    }

    public @NotNull Long getPoints() {
        return points;
    }

    public UpdateGameUserRequest setPoints(@NotNull Long points) {
        this.points = points;
        return this;
    }
}
