package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents the API response payload for user-specific game operations, providing the necessary user data within a game context.")
public class GameUserApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("color")
    @NotNull
    private String color;

    @JsonProperty("points")
    @NotNull
    private Long points;

    @JsonProperty("userId")
    @NotNull
    private String userId;

    public @NotNull Long getId() {
        return id;
    }

    public GameUserApiResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull String getUsername() {
        return username;
    }

    public GameUserApiResponse setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getColor() {
        return color;
    }

    public GameUserApiResponse setColor(@NotNull String color) {
        this.color = color;
        return this;
    }

    public @NotNull Long getPoints() {
        return points;
    }

    public GameUserApiResponse setPoints(@NotNull Long points) {
        this.points = points;
        return this;
    }

    public @NotNull String getUserId() {
        return userId;
    }

    public GameUserApiResponse setUserId(@NotNull String userId) {
        this.userId = userId;
        return this;
    }
}
