package fr.cgi.learninghub.flashquizz.model.quizz;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Represents the API response payload for retrieving quizz data for the home view, presenting summarized quizz information.")
public class HomeQuizzApiResponse {
    @NotNull
    private Long id;

    @NotNull
    private String title;

    @NotNull
    private String image;

    @NotNull
    private Date creationDate;

    @NotNull
    private boolean isDeleted;

    @NotNull
    private boolean isPublic;

    @NotNull
    private int questions;

    @NotNull
    private String authorId;

    @NotNull
    private DisplayRanking displayRanking;

    @NotNull
    private NbOfWinnersDisplayed nbOfWinnersDisplayed;

    public HomeQuizzApiResponse(Quizz quizz, int questions) {
        this.id = quizz.id;
        this.title = quizz.getTitle();
        this.image = quizz.getImage();
        this.creationDate = quizz.getCreationDate();
        this.isDeleted = quizz.isDeleted();
        this.isPublic = quizz.isPublic();
        this.questions = questions;
        this.authorId = quizz.getAuthorId();
        this.displayRanking = quizz.getDisplayRanking();
        this.nbOfWinnersDisplayed = quizz.getNbOfWinnersDisplayed();
    }

    public HomeQuizzApiResponse(Quizz quizz) {
        this.id = quizz.id;
        this.title = quizz.getTitle();
        this.image = quizz.getImage();
        this.creationDate = quizz.getCreationDate();
        this.isDeleted = quizz.isDeleted();
        this.isPublic = quizz.isPublic();
        this.questions = quizz.getQuestions() != null ? quizz.getQuestions().size() : 0;
        this.authorId = quizz.getAuthorId();
        this.displayRanking = quizz.getDisplayRanking();
        this.nbOfWinnersDisplayed = quizz.getNbOfWinnersDisplayed();
    }

    public @NotNull Date getCreationDate() {
        return creationDate;
    }

    public HomeQuizzApiResponse setCreationDate(@NotNull Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public @NotNull String getImage() {
        return image;
    }

    public HomeQuizzApiResponse setImage(@NotNull String image) {
        this.image = image;
        return this;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public HomeQuizzApiResponse setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    public @NotNull Long getId() {
        return id;
    }

    public HomeQuizzApiResponse setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull boolean isDeleted() { return isDeleted; }

    public HomeQuizzApiResponse setIsDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public @NotNull boolean isPublic() { return isPublic; }

    public HomeQuizzApiResponse setIsPublic(boolean isPublic) {
        this.isPublic = isPublic;
        return this;
    }

    public int getQuestions() {
        return questions;
    }

    public HomeQuizzApiResponse setQuestions(int questions) {
        this.questions = questions;
        return this;
    }

    public @NotNull String getAuthorId() {
        return authorId;
    }

    public @NotNull DisplayRanking getDisplayRanking() {
        return displayRanking;
    }

    public HomeQuizzApiResponse setDisplayRanking(@NotNull DisplayRanking displayRanking) {
        this.displayRanking = displayRanking;
        return this;
    }

    public @NotNull NbOfWinnersDisplayed getNbOfWinnersDisplayed() {
        return nbOfWinnersDisplayed;
    }

    public HomeQuizzApiResponse setNbOfWinnersDisplayed(@NotNull NbOfWinnersDisplayed nbOfWinnersDisplayed) {
        this.nbOfWinnersDisplayed = nbOfWinnersDisplayed;
        return this;
    }
}
