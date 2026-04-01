package fr.cgi.learninghub.flashquizz.model.gameUser;

import com.fasterxml.jackson.annotation.JsonProperty;

import fr.cgi.learninghub.flashquizz.entities.Avatar;
import fr.cgi.learninghub.flashquizz.entities.GameUser;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User participant details for a game.")
public class GameUserApiResponse {

    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("username")
    @NotNull
    private String username;

    @JsonProperty("color")
    private String color;

    @JsonProperty("points")
    @NotNull
    private Long points;

    @JsonProperty("externalId")
    private String externalId;

    @JsonProperty("isActive")
    @NotNull
    private Boolean isActive;

    @JsonProperty("avatarEyes")
    private Short avatarEyes;

    @JsonProperty("avatarMouth")
    private Short avatarMouth;

    public GameUserApiResponse() {
    }

    public GameUserApiResponse(GameUser entity) {
        this.id = entity.getId();
        this.username = entity.getUsername();
        this.color = entity.getColor();
        this.points = entity.getPoints() != null ? entity.getPoints() : 0L;
        this.externalId = entity.getExternalId();
        this.isActive = entity.isActive() != null ? entity.isActive() : Boolean.TRUE;

        Avatar avatar = entity.getAvatar();
        if (avatar != null) {
            this.avatarEyes = avatar.getEyes();
            this.avatarMouth = avatar.getMouth();
        }
    }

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

    public String getColor() {
        return color;
    }

    public GameUserApiResponse setColor(String color) {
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

    public String getExternalId() {
        return externalId;
    }

    public GameUserApiResponse setExternalId(String externalId) {
        this.externalId = externalId;
        return this;
    }

    public @NotNull Boolean getIsActive() {
        return isActive;
    }

    public GameUserApiResponse setIsActive(@NotNull Boolean isActive) {
        this.isActive = isActive;
        return this;
    }

    public Short getAvatarEyes() {
        return avatarEyes;
    }

    public GameUserApiResponse setAvatarEyes(Short avatarEyes) {
        this.avatarEyes = avatarEyes;
        return this;
    }

    public Short getAvatarMouth() {
        return avatarMouth;
    }

    public GameUserApiResponse setAvatarMouth(Short avatarMouth) {
        this.avatarMouth = avatarMouth;
        return this;
    }
}
