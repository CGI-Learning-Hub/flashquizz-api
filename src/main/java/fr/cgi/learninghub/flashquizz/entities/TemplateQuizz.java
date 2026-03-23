package fr.cgi.learninghub.flashquizz.entities;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "template_quizz")
public class TemplateQuizz extends PanacheEntity {

    @OneToOne
    @JoinColumn(name = "quizz_id", nullable = false, unique = true)
    private Quizz quizz;

    @Column(name = "description")
    private String description;

    public TemplateQuizz() {}

    public TemplateQuizz(Quizz quizz, String description) {
        this.quizz = quizz;
        this.description = description;
    }

    public Quizz getQuizz() { return quizz; }
    public TemplateQuizz setQuizz(Quizz quizz) { this.quizz = quizz; return this; }

    public String getDescription() { return description; }
    public TemplateQuizz setDescription(String description) { this.description = description; return this; }

    public Long getId() { return id; }
}