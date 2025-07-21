package fr.cgi.learninghub.flashquizz.entities;

import fr.cgi.learninghub.flashquizz.model.gameUser.CreateGameUserRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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

    @ManyToOne
    @JoinColumn(name = "game_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Game game;

    public GameUser (Game game, CreateGameUserRequest createGameUserRequest) {
        this.game = game;
        this.username = createGameUserRequest.getUsername();
        this.color = createGameUserRequest.getColor();
        this.points = createGameUserRequest.getPoints() != null ? createGameUserRequest.getPoints() : 0L;
        this.externalId = createGameUserRequest.getExternalId();
    }

    public GameUser() {}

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

    public Long getId() {
        return id;
    }
}
