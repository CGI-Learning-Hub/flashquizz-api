package fr.cgi.learninghub.flashquizz.exception.game;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameQuizzMismatchException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.BAD_REQUEST)
            .entity("Game does not belong to the specified quizz")
            .build();

    public GameQuizzMismatchException() {
        super(DEFAULT_RESPONSE);
    }
}
