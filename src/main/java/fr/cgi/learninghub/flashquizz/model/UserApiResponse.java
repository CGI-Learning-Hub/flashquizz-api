package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents the API response payload for retrieving user details, ensuring a consistent format for user data.")
public class UserApiResponse {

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

    public UserApiResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull String getUsername() {
        return username;
    }

    public UserApiResponse setUsername(@NotNull String username) {
        this.username = username;
        return this;
    }

    public @NotNull String getImage() {
        return image;
    }

    public UserApiResponse setImage(@NotNull String image) {
        this.image = image;
        return this;
    }

    public @NotNull String getEmail() {
        return email;
    }

    public UserApiResponse setEmail(@NotNull String email) {
        this.email = email;
        return this;
    }
}
