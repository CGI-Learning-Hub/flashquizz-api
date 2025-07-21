package fr.cgi.learninghub.flashquizz.exception.gameUser;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameUserCreateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while creating Game User")
            .build();

    public GameUserCreateException() {
        super(DEFAULT_RESPONSE);
    }
}
