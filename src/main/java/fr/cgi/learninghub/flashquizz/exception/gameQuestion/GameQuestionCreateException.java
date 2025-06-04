package fr.cgi.learninghub.flashquizz.exception.gameQuestion;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameQuestionCreateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while creating Game Question")
            .build();

    public GameQuestionCreateException() {
        super(DEFAULT_RESPONSE);
    }
}
