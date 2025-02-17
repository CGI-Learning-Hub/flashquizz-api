package fr.cgi.learninghub.flashquizz.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import fr.cgi.learninghub.flashquizz.model.choice.CreateChoiceRequest;

@Entity
@Table(name = "choice")
public class Choice extends PanacheEntity implements Authorizable{

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Question question;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    public Choice(CreateChoiceRequest createChoiceRequest, Question question){
        this.setQuestion(question)
                .setTitle(createChoiceRequest.getTitle())
                .setIsCorrect(createChoiceRequest.isCorrect());
    }

    public Choice() {    }

    public Question getQuestion() {
        return question;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public Choice setQuestion(Question question) {
        this.question = question;
        return this;
    }

    public Choice setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
        return this;
    }

    public Choice setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getAuthorId(){
        return this.question.getQuizz().getAuthorId();
    }
}
