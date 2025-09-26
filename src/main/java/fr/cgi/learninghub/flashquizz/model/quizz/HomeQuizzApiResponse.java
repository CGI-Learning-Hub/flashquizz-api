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
    private boolean isTrash;

    private Date deletedAt;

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

    public HomeQuizzApiResponse(Quizz quizz) {
        this.id = quizz.id;
        this.title = quizz.getTitle();
        this.image = quizz.getImage();
        this.creationDate = quizz.getCreationDate();
        this.isTrash = quizz.isTrash();
        this.deletedAt = quizz.getDeletedAt();
        this.isPublic = quizz.isPublic();
        this.authorId = quizz.getAuthorId();
        this.displayRanking = quizz.getDisplayRanking();
        this.nbOfWinnersDisplayed = quizz.getNbOfWinnersDisplayed();

        this.questions = (quizz.getQuestions() == null)
                ? 0
                : (int) quizz.getQuestions().stream()
                .filter(q -> q.getDeletedAt() == null)
                .count();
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

    public @NotNull boolean isTrash() { return isTrash; }

    public HomeQuizzApiResponse setIsTrash(boolean isTrash) {
        this.isTrash = isTrash;
        return this;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public HomeQuizzApiResponse setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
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
