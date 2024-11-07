package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class UserResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("image")
    @NotNull
    private String image;

    @JsonProperty("email")
    @NotNull
    private String email;


    public @NotNull Long getId() {
        return id;
    }

    public UserResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull String getUsername() {
        return username;
    }

    public UserResponse setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getImage() {
        return image;
    }

    public UserResponse setImage(@NotNull String image) {
        this.image = image;
        return this;
    }

    public @NotNull String getEmail() {
        return email;
    }

    public UserResponse setEmail(@NotNull String email) {
        this.email = email;
        return this;
    }
}
