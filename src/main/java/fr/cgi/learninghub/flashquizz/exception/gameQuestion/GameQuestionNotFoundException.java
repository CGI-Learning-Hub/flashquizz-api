package fr.cgi.learninghub.flashquizz.exception.gameQuestion;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameQuestionNotFoundException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
          .entity("Game question not found")
          .build();

  public GameQuestionNotFoundException() {
    super(DEFAULT_RESPONSE);
  }
}
