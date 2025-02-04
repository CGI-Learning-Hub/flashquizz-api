package fr.cgi.learninghub.flashquizz.exception.quizz;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;


public class QuizzToTrashException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error putting Quizz to trash")
            .build();

    public QuizzToTrashException() {
        super(DEFAULT_RESPONSE);
    }
}
