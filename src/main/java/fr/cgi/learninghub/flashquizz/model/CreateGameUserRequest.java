package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents the request payload for adding a user to a game, including all required user information for the creation process.")
public class CreateGameUserRequest {

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("color")
    @NotNull
    private String color;

    public @NotNull String getUsername() {
        return username;
    }

    public CreateGameUserRequest setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getColor() {
        return color;
    }

    public CreateGameUserRequest setColor(@NotNull String color) {
        this.color = color;
        return this;
    }
}
