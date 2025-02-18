package fr.cgi.learninghub.flashquizz.exception.choice;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class ChoiceUpdateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while updating Choice")
            .build();

    public ChoiceUpdateException() {
        super(DEFAULT_RESPONSE);
    }
}
