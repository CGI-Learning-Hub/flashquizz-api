package fr.cgi.learninghub.flashquizz.exception.quizz;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuizzCreateException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
          .entity("Error while creating Quizz")
          .build();

  public QuizzCreateException() {
    super(DEFAULT_RESPONSE);
  }
}
