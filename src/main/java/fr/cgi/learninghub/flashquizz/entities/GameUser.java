package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.model.gameUser.CreateGameUserRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.json.Json;
import jakarta.json.JsonObjectBuilder;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "game_user")
public class GameUser extends PanacheEntity {
    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "color")
    private String color;

    @Column(name = "points")
    private Long points;

    @Column(name = "external_id")
    private String externalId;

    @Column(name = "is_active")
    private Boolean isActive = Boolean.TRUE;

    @CreationTimestamp
    @Column(name = "creation_date", nullable = false)
    private Date creationDate;

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Game game;

    @OneToMany(mappedBy = "gameUser", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<GameResponse> responses = new ArrayList<>();

    @OneToOne(mappedBy = "gameUser", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Avatar avatar;

    public GameUser(Game game, CreateGameUserRequest createGameUserRequest) {
        this.game = game;
        this.username = createGameUserRequest.getUsername();
        this.color = createGameUserRequest.getColor();
        this.points = createGameUserRequest.getPoints() != null ? createGameUserRequest.getPoints() : 0L;
        this.externalId = createGameUserRequest.getExternalId();
        this.isActive = createGameUserRequest.isActive();

        // Créer l'avatar si eyes et mouth sont fournis
        if (createGameUserRequest.getAvatarEyes() != null && createGameUserRequest.getAvatarMouth() != null) {
            this.setAvatar(
                    new Avatar(this, createGameUserRequest.getAvatarEyes(), createGameUserRequest.getAvatarMouth()));
        }
    }

    public GameUser() {
    }

    public String getUsername() {
        return username;
    }

    public GameUser setUsername(String username) {
        this.username = username;
        return this;
    }

    public String getColor() {
        return color;
    }

    public GameUser setColor(String color) {
        this.color = color;
        return this;
    }

    public Long getPoints() {
        return points;
    }

    public GameUser setPoints(Long points) {
        this.points = points;
        return this;
    }

    public String getExternalId() {
        return externalId;
    }

    public GameUser setExternalId(String externalId) {
        this.externalId = externalId;
        return this;
    }

    public Game getGame() {
        return game;
    }

    public GameUser setGame(Game game) {
        this.game = game;
        return this;
    }

    public Boolean isActive() {
        return isActive;
    }

    public GameUser setIsActive(Boolean active) {
        this.isActive = active;
        return this;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public GameUser setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public Avatar getAvatar() {
        return avatar;
    }

    public GameUser setAvatar(Avatar avatar) {
        this.avatar = avatar;
        if (avatar != null) {
            avatar.setGameUser(this);
        }
        return this;
    }

    public Long getId() {
        return id;
    }

    public JsonObjectBuilder toJsonObjectBuilder() {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add(Field.ID, this.getId())
                .add(Field.USERNAME, this.getUsername())
                .add(Field.POINTS, this.getPoints() != null ? this.getPoints() : 0L);

        if (this.getColor() != null) {
            builder.add(Field.COLOR, this.getColor());
        }

        if (this.getExternalId() != null) {
            builder.add(Field.EXTERNAL_ID, this.getExternalId());
        }

        if (this.getAvatar() != null) {
            builder.add(Field.AVATAR_EYES, this.getAvatar().getEyes());
            builder.add(Field.AVATAR_MOUTH, this.getAvatar().getMouth());
        }

        return builder;
    }
}