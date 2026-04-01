package fr.cgi.learninghub.flashquizz.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "avatar")
public class Avatar {

    @Id
    @Column(name = "game_user_id")
    private Long gameUserId;

    @OneToOne
    @MapsId
    @JoinColumn(name = "game_user_id")
    private GameUser gameUser;

    @Column(name = "eyes", nullable = false)
    private Short eyes;

    @Column(name = "mouth", nullable = false)
    private Short mouth;

    public Avatar() {}

    public Avatar(GameUser gameUser, Short eyes, Short mouth) {
        this.gameUser = gameUser;
        this.eyes = eyes;
        this.mouth = mouth;
    }

    public Long getGameUserId() {
        return gameUserId;
    }

    public GameUser getGameUser() {
        return gameUser;
    }

    public Avatar setGameUser(GameUser gameUser) {
        this.gameUser = gameUser;
        return this;
    }

    public Short getEyes() {
        return eyes;
    }

    public Avatar setEyes(Short eyes) {
        this.eyes = eyes;
        return this;
    }

    public Short getMouth() {
        return mouth;
    }

    public Avatar setMouth(Short mouth) {
        this.mouth = mouth;
        return this;
    }
}