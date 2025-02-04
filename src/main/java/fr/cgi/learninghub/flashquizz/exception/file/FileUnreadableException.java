package fr.cgi.learninghub.flashquizz.exception.file;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class FileUnreadableException extends WebApplicationException {

    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("File unreadable")
            .build();

    public FileUnreadableException() {
        super(DEFAULT_RESPONSE);
    }
}
