package fr.cgi.learninghub.flashquizz.exception.gameQuestion;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class GameQuestionUpdateException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
          .entity("Error while updating Game Question")
          .build();

  public GameQuestionUpdateException() {
    super(DEFAULT_RESPONSE);
  }
}
