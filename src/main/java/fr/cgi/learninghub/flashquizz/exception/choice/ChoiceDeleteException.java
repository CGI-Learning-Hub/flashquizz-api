package fr.cgi.learninghub.flashquizz.exception.choice;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

public class ChoiceDeleteException extends WebApplicationException {
  static final Response DEFAULT_RESPONSE = Response.status(Response.Status.INTERNAL_SERVER_ERROR)
          .entity("Error while deleting this question choice")
          .build();

  public ChoiceDeleteException() {
    super(DEFAULT_RESPONSE);
  }
}
