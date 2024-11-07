package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public class CreateGameQuestionBody {

    @JsonProperty("begin")
    @NotNull
    private Date begin;

    public @NotNull Date getBegin() {
        return begin;
    }

    public CreateGameQuestionBody setBegin(@NotNull Date begin) {
        this.begin = begin;
        return this;
    }
}
