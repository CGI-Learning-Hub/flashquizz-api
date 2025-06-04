package fr.cgi.learninghub.flashquizz.exception.game;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameUpdateException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
          .entity("Error while updating Game")
          .build();

  public GameUpdateException() {
    super(DEFAULT_RESPONSE);
  }
}
