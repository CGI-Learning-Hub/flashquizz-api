package fr.cgi.learninghub.flashquizz.exception.file;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;


public class FileDownloadException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("Error downloading file")
            .build();

    public FileDownloadException() {
        super(DEFAULT_RESPONSE);
    }
}

