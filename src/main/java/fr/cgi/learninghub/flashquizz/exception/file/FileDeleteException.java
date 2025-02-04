package fr.cgi.learninghub.flashquizz.exception.file;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;


public class FileDeleteException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error deleting file")
            .build();

    public FileDeleteException() {
        super(DEFAULT_RESPONSE);
    }
}
