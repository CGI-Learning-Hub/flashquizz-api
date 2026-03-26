package fr.cgi.learninghub.flashquizz.exception.question;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class QuestionDuplicateException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
      .entity("Error while duplicating question")
      .build();

  public QuestionDuplicateException() {
    super(DEFAULT_RESPONSE);
  }
}