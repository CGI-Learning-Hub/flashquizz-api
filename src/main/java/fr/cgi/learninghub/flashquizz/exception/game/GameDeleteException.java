package fr.cgi.learninghub.flashquizz.exception.game;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameDeleteException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
          .entity("Error while deleting Game")
          .build();

  public GameDeleteException() {
    super(DEFAULT_RESPONSE);
  }
}
