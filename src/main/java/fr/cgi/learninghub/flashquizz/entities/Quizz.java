package fr.cgi.learninghub.flashquizz.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import fr.cgi.learninghub.flashquizz.enums.DisplayRanking;
import fr.cgi.learninghub.flashquizz.enums.NbOfWinnersDisplayed;
import fr.cgi.learninghub.flashquizz.model.quizz.CreateQuizzRequest;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "quizz")
public class Quizz extends PanacheEntity implements Authorizable {

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "image", nullable = false)
    private String image;

    @Column(name = "public", nullable = false)
    private boolean isPublic;

    @Enumerated(EnumType.STRING)
    @Column(name = "display_ranking", nullable = false)
    private DisplayRanking displayRanking;

    @Enumerated(EnumType.STRING)
    @Column(name = "nb_winners_displayed", nullable = false)
    private NbOfWinnersDisplayed nbOfWinnersDisplayed;

    @CreationTimestamp
    @Column(name = "creation_date", nullable = false)
    private Date creationDate;

    @UpdateTimestamp
    @Column(name = "modification_date", nullable = false)
    private Date modificationDate;

    @Column(name = "author_id", nullable = false)
    private String authorId;

    @Column(name = "trash", nullable = false)
    private boolean isTrash;

    @Column(name = "deleted_at")
    private Date deletedAt;

    @OneToMany(mappedBy = "quizz", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Question> questions;

    @OneToMany(mappedBy = "quizz", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Game> games;

    @OneToOne(mappedBy = "quizz", cascade = CascadeType.ALL, orphanRemoval = true)
    private TemplateQuizz templateQuizz;

    public Quizz(CreateQuizzRequest createQuizzRequest, String userId){
        setTitle(createQuizzRequest.getTitle())
            .setImage(
                createQuizzRequest.getImageMetadata() != null && createQuizzRequest.getImageMetadata().getFileId() != null
                    ? createQuizzRequest.getImageMetadata().getFileId()
                    : null
            )
            .setPublic(createQuizzRequest.isPublic())
            .setDisplayRanking(createQuizzRequest.getDisplayRanking())
            .setNbOfWinnersDisplayed(createQuizzRequest.getNbOfWinnersDisplayed())
            .setAuthorId(userId)
            .setTrash(false)
            .setDeletedAt(null);
    }

    public Quizz(Quizz quizz) {
        this.setTitle(quizz.getTitle())
                .setImage(quizz.getImage())
                .setPublic(quizz.isPublic())
                .setDisplayRanking(quizz.getDisplayRanking())
                .setNbOfWinnersDisplayed(quizz.getNbOfWinnersDisplayed())
                .setAuthorId(quizz.getAuthorId())
                .setQuestions(quizz.getQuestions())
                .setGames(quizz.getGames())
                .setTrash(quizz.isTrash())
                .setDeletedAt(quizz.getDeletedAt());
    }

    public Quizz(){

    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Quizz setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getImage() {
        return image;
    }

    public Quizz setImage(String image) {
        this.image = image;
        return this;
    }

    public boolean isPublic() {
        return isPublic;
    }

    public Quizz setPublic(boolean aPublic) {
        isPublic = aPublic;
        return this;
    }

    public DisplayRanking getDisplayRanking() {
        return displayRanking;
    }

    public Quizz setDisplayRanking(DisplayRanking displayRanking) {
        this.displayRanking = displayRanking;
        return this;
    }

    public NbOfWinnersDisplayed getNbOfWinnersDisplayed() {
        return nbOfWinnersDisplayed;
    }

    public Quizz setNbOfWinnersDisplayed(NbOfWinnersDisplayed nbOfWinnersDisplayed) {
        this.nbOfWinnersDisplayed = nbOfWinnersDisplayed;
        return this;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public Quizz setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
        return this;
    }

    public Date getModificationDate() {
        return modificationDate;
    }

    public Quizz setModificationDate(Date modificationDate) {
        this.modificationDate = modificationDate;
        return this;
    }

    public String getAuthorId() {
        return authorId;
    }

    public Quizz setAuthorId(String authorId) {
        this.authorId = authorId;
        return this;
    }

    public boolean isTrash() {
        return isTrash;
    }

    public Quizz setTrash(boolean trash) {
        isTrash = trash;
        return this;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public Quizz setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public Quizz setQuestions(List<Question> questions) {
        this.questions = questions;
        return this;
    }

    public List<Game> getGames() {
        return games;
    }

    public Quizz setGames(List<Game> games) {
        this.games = games;
        return this;
    }

    public Quizz update(Quizz newQuizz) {
        this.setTitle(newQuizz.getTitle())
                .setPublic(newQuizz.isPublic())
                .setDisplayRanking(newQuizz.getDisplayRanking())
                .setNbOfWinnersDisplayed(newQuizz.getNbOfWinnersDisplayed())
                .setAuthorId(newQuizz.getAuthorId());
        if (newQuizz.getImage() != null) {
            this.setImage(newQuizz.getImage());
        }
        return this;
    }

    public TemplateQuizz getTemplateQuizz() { return templateQuizz; }
    public boolean isTemplate() { return templateQuizz != null; }
}
