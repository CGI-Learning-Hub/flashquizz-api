package fr.cgi.learninghub.flashquizz.model;


import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "ResponseQuizz object representing the response to the route GET /quizz")
public class ResponseQuizz {
    @JsonProperty("id")
    @NotNull
    private Long id;

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("image")
    @NotNull
    private String image;

    @JsonProperty("public")
    @NotNull
    private boolean isPublic;

    @JsonProperty("display_ranking")
    @NotNull
    private DisplayRanking displayRanking;

    @JsonProperty("nb_winners_displayed")
    @NotNull
    private NbOfWinnersDisplayed nbOfWinnersDisplayed;

    @JsonProperty("creation_date")
    @NotNull
    private Date creationDate;

    @JsonProperty("modification_date")
    @NotNull
    private Date modificationDate;

    @JsonProperty("author_id")
    @NotNull
    private String authorId;

    public @NotNull String getAuthorId() {
        return authorId;
    }

    public ResponseQuizz setAuthorId(@NotNull String authorId) {
        this.authorId = authorId;
        return this;
    }

    public @NotNull Date getModificationDate() {
        return modificationDate;
    }

    public ResponseQuizz setModificationDate(@NotNull Date modificationDate) {
        this.modificationDate = modificationDate;
        return this;
    }

    public @NotNull Date getCreationDate() {
        return creationDate;
    }

    public ResponseQuizz setCreationDate(@NotNull Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public @NotNull NbOfWinnersDisplayed getNbOfWinnersDisplayed() {
        return nbOfWinnersDisplayed;
    }

    public ResponseQuizz setNbOfWinnersDisplayed(@NotNull NbOfWinnersDisplayed nbOfWinnersDisplayed) {
        this.nbOfWinnersDisplayed = nbOfWinnersDisplayed;
        return this;
    }

    public @NotNull DisplayRanking getDisplayRanking() {
        return displayRanking;
    }

    public ResponseQuizz setDisplayRanking(@NotNull DisplayRanking displayRanking) {
        this.displayRanking = displayRanking;
        return this;
    }

    @NotNull
    public boolean isPublic() {
        return isPublic;
    }

    public ResponseQuizz setPublic(@NotNull boolean aPublic) {
        isPublic = aPublic;
        return this;
    }

    public @NotNull String getImage() {
        return image;
    }

    public ResponseQuizz setImage(@NotNull String image) {
        this.image = image;
        return this;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public ResponseQuizz setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    public @NotNull Long getId() {
        return id;
    }

    public ResponseQuizz setId(@NotNull Long id) {
        this.id = id;
        return this;
    }
}
