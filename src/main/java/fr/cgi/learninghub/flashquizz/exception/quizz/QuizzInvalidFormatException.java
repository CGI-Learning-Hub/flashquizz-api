package fr.cgi.learninghub.flashquizz.exception.quizz;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuizzInvalidFormatException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalid quizz ID format")
            .build();

    public QuizzInvalidFormatException() {
        super(DEFAULT_RESPONSE);
    }
}

