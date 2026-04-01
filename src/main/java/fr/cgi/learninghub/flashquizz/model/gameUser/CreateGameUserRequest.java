package fr.cgi.learninghub.flashquizz.model.gameUser;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;

@Schema(description = "Represents the request payload for creating a new game user, including all required attributes.")
public class CreateGameUserRequest {

    @RestForm("username")
    @PartType("text/plain")
    @NotNull
    @JsonProperty("username")
    private String username;

    @RestForm("color")
    @PartType("text/plain")
    @JsonProperty("color")
    private String color;

    @RestForm("points")
    @PartType("text/plain")
    @JsonProperty("points")
    private Long points;

    @RestForm("externalId")
    @PartType("text/plain")
    @JsonProperty("externalId")
    private String externalId;

    @RestForm("isActive")
    @PartType("text/plain")
    @JsonProperty("isActive")
    private Boolean isActive = Boolean.TRUE;

    @RestForm("avatarEyes")
    @PartType("text/plain")
    @JsonProperty("avatarEyes")
    private Short avatarEyes;

    @RestForm("avatarMouth")
    @PartType("text/plain")
    @JsonProperty("avatarMouth")
    private Short avatarMouth;

    public String getUsername() {
        return username;
    }

    public CreateGameUserRequest setUsername(String username) {
        this.username = username;
        return this;
    }

    public String getColor() {
        return color;
    }

    public CreateGameUserRequest setColor(String color) {
        this.color = color;
        return this;
    }

    public Long getPoints() {
        return points;
    }

    public CreateGameUserRequest setPoints(Long points) {
        this.points = points;
        return this;
    }

    public String getExternalId() {
        return externalId;
    }

    public CreateGameUserRequest setExternalId(String externalId) {
        this.externalId = externalId;
        return this;
    }

    public Boolean isActive() {
        return isActive;
    }

    public CreateGameUserRequest setIsActive(Boolean active) {
        this.isActive = active;
        return this;
    }

    public Short getAvatarEyes() {
        return avatarEyes;
    }

    public CreateGameUserRequest setAvatarEyes(Short avatarEyes) {
        this.avatarEyes = avatarEyes;
        return this;
    }

    public Short getAvatarMouth() {
        return avatarMouth;
    }

    public CreateGameUserRequest setAvatarMouth(Short avatarMouth) {
        this.avatarMouth = avatarMouth;
        return this;
    }
}
