package fr.cgi.learninghub.flashquizz.model;

import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.RestForm;

@Schema(description = "QuizzTrash object representing the data sent to the route PATCH /quizz/{id}/trash")
public class QuizzTrashBody {

    @NotNull
    private Boolean deleted;

    public Boolean getDeleted() {
        return deleted;
    }

    public QuizzTrashBody setDeleted(Boolean deleted) {
        this.deleted = deleted;
        return this;
    }
}
