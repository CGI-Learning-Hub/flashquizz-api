package fr.cgi.learninghub.flashquizz.exception.file;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;


public class FileNotFoundException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
            .entity("File not found")
            .build();

    public FileNotFoundException() {
        super(DEFAULT_RESPONSE);
    }
}
