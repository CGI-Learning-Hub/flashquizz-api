package fr.cgi.learninghub.flashquizz.exception.quizz;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuizzDuplicateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while duplicating Quizz")
            .build();

    public QuizzDuplicateException() {
        super(DEFAULT_RESPONSE);
    }
}
