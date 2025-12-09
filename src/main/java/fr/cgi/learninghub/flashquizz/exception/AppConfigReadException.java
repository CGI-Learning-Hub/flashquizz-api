package fr.cgi.learninghub.flashquizz.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

public class AppConfigReadException extends WebApplicationException {
    public AppConfigReadException(String message) {
        super(Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(Map.of(
                        "error", "sso.proxy.app.config.read.exception",
                        "message", message
                ))
                .type(MediaType.APPLICATION_JSON)
                .build());
    }
}
