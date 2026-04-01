package fr.cgi.learninghub.flashquizz.model.template;

import fr.cgi.learninghub.flashquizz.entities.TemplateQuizz;
import fr.cgi.learninghub.flashquizz.model.quizz.QuizzApiResponse;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TemplateQuizzApiResponse {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("description")
    private String description;

    @JsonProperty("quizz")
    private QuizzApiResponse quizz;

    public TemplateQuizzApiResponse(TemplateQuizz template) {
        this.id = template.getId();
        this.description = template.getDescription();
        this.quizz = new QuizzApiResponse(template.getQuizz(), null);
    }
}