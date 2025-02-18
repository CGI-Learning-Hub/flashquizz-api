package fr.cgi.learninghub.flashquizz.exception.choice;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class ChoiceNotFoundException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
            .entity("Choice not found")
            .build();

    public ChoiceNotFoundException() {
        super(DEFAULT_RESPONSE);
    }
}
