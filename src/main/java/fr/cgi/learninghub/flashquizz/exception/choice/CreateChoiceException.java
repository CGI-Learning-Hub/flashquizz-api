package fr.cgi.learninghub.flashquizz.exception.choice;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class CreateChoiceException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while creating this question choice")
            .build();

    public CreateChoiceException() {
        super(DEFAULT_RESPONSE);
    }
}
