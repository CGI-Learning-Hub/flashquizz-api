package fr.cgi.learninghub.flashquizz.exception.response;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class ResponseCreateException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error while creating Response")
            .build();

    public ResponseCreateException() {
        super(DEFAULT_RESPONSE);
    }
}
