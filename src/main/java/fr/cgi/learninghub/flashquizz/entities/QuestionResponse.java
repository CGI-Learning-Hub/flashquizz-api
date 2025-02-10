package fr.cgi.learninghub.flashquizz.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import fr.cgi.learninghub.flashquizz.model.question_response.CreateResponseBody;

@Entity
@Table(name = "question_response")
public class QuestionResponse extends PanacheEntity implements Authorizable{

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Question question;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect;

    public QuestionResponse(CreateResponseBody createResponseBody, Question question){
        this.setQuestion(question)
                .setTitle(createResponseBody.getTitle())
                .setIsCorrect(createResponseBody.isCorrect());
    }

    public QuestionResponse() {    }

    public Question getQuestion() {
        return question;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCorrect() {
        return isCorrect;
    }

    public QuestionResponse setQuestion(Question question) {
        this.question = question;
        return this;
    }

    public QuestionResponse setIsCorrect(boolean isCorrect) {
        this.isCorrect = isCorrect;
        return this;
    }

    public QuestionResponse setTitle(String title) {
        this.title = title;
        return this;
    }

    public String getAuthorId(){
        return this.question.getQuizz().getAuthorId();
    }
}
