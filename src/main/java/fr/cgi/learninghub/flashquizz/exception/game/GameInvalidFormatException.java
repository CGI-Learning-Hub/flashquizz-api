package fr.cgi.learninghub.flashquizz.exception.game;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameInvalidFormatException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.BAD_REQUEST)
            .entity("Invalid game ID format")
            .build();

    public GameInvalidFormatException() {
        super(DEFAULT_RESPONSE);
    }
}

