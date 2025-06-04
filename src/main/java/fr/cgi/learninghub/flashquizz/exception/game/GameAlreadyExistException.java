package fr.cgi.learninghub.flashquizz.exception.game;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameAlreadyExistException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.CONFLICT)
          .entity("Game already exists")
          .build();

  public GameAlreadyExistException() {
    super(DEFAULT_RESPONSE);
  }
}
