package fr.cgi.learninghub.flashquizz.exception.question;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuestionUpdateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while updating Question")
            .build();

    public QuestionUpdateException() {
        super(DEFAULT_RESPONSE);
    }
}
