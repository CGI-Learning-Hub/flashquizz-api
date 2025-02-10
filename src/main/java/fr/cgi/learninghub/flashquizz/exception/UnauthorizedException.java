package fr.cgi.learninghub.flashquizz.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class UnauthorizedException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.UNAUTHORIZED)
            .entity("Unauthorized access to resource")
            .build();

    public UnauthorizedException() {
        super(DEFAULT_RESPONSE);
    }
}

