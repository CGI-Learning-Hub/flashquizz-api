package fr.cgi.learninghub.flashquizz.exception.question;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuestionNotFoundException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
            .entity("Question not found")
            .build();

    public QuestionNotFoundException() {
        super(DEFAULT_RESPONSE);
    }
}
