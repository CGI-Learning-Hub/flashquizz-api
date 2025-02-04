package fr.cgi.learninghub.flashquizz.model.quizz;

import fr.cgi.learninghub.flashquizz.entities.Quizz;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;

@Schema(description = "ResponseQuizz object representing the response to the route GET /quizz")
public class ResponseHomeQuizz {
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

    public ResponseHomeQuizz(Quizz quizz, int questions) {
        this.id = quizz.id;
        this.title = quizz.getTitle();
        this.image = quizz.getImage();
        this.creationDate = quizz.getCreationDate();
        this.isDeleted = quizz.isDeleted();
        this.isPublic = quizz.isPublic();
        this.questions = questions;
    }

    public ResponseHomeQuizz() {}

    public @NotNull Date getCreationDate() {
        return creationDate;
    }

    public ResponseHomeQuizz setCreationDate(@NotNull Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public @NotNull String getImage() {
        return image;
    }

    public ResponseHomeQuizz setImage(@NotNull String image) {
        this.image = image;
        return this;
    }

    public @NotNull String getTitle() {
        return title;
    }

    public ResponseHomeQuizz setTitle(@NotNull String title) {
        this.title = title;
        return this;
    }

    public @NotNull Long getId() {
        return id;
    }

    public ResponseHomeQuizz setId(@NotNull Long id) {
        this.id = id;
        return this;
    }

    public @NotNull boolean isDeleted() { return isDeleted; }

    public ResponseHomeQuizz setIsDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public @NotNull boolean isPublic() { return isPublic; }

    public ResponseHomeQuizz setIsPublic(boolean isPublic) {
        this.isPublic = isPublic;
        return this;
    }

    public int getQuestions() {
        return questions;
    }

    public ResponseHomeQuizz setQuestions(int questions) {
        this.questions = questions;
        return this;
    }
}
