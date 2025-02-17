package fr.cgi.learninghub.flashquizz.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.Date;
@Schema(description = "Represents the request payload for creating a game question, encapsulating all necessary details for the operation.")
public class CreateGameQuestionRequest {

    @JsonProperty("begin")
    @NotNull
    private Date begin;

    public @NotNull Date getBegin() {
        return begin;
    }

    public CreateGameQuestionRequest setBegin(@NotNull Date begin) {
        this.begin = begin;
        return this;
    }
}
