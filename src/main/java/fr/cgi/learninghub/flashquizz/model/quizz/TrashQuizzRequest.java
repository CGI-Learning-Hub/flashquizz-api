package fr.cgi.learninghub.flashquizz.model.quizz;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents the request payload for moving a quizz to trash, capturing the required action parameters.")
public class TrashQuizzRequest {

    @NotNull
    private Boolean trash;

    public Boolean getTrash() {
        return trash;
    }

    public TrashQuizzRequest setTrash(Boolean trash) {
        this.trash = trash;
        return this;
    }
}
