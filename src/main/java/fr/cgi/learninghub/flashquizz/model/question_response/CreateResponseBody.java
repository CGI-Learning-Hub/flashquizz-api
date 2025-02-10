package fr.cgi.learninghub.flashquizz.model.question_response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import fr.cgi.learninghub.flashquizz.entities.QuestionResponse;
import jakarta.validation.constraints.NotNull;

public class CreateResponseBody {

    @JsonProperty("title")
    @NotNull
    private String title;

    @JsonProperty("is_correct")
    @NotNull
    private boolean isCorrect;

    public CreateResponseBody(QuestionResponse questionResponse) {
        this.title = questionResponse.getTitle();
        this.isCorrect = questionResponse.isCorrect();
    }

    public CreateResponseBody() {}

    public  String getTitle() {
        return title;
    }

    public CreateResponseBody setTitle(String title) {
        this.title = title;
        return this;
    }
    @JsonIgnore
    public boolean isCorrect() {
        return isCorrect;
    }

    public CreateResponseBody setCorrect(boolean correct) {
        isCorrect = correct;
        return this;
    }
}
