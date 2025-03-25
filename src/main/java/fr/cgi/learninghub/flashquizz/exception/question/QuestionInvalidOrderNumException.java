package fr.cgi.learninghub.flashquizz.exception.question;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuestionInvalidOrderNumException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.BAD_REQUEST)
            .entity("Question invalid order number")
            .build();

    public QuestionInvalidOrderNumException() {
        super(DEFAULT_RESPONSE);
    }
}
