package fr.cgi.learninghub.flashquizz.exception.game;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameNotFoundException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
            .entity("Game not found")
            .build();

    public GameNotFoundException() {
        super(DEFAULT_RESPONSE);
    }
}
