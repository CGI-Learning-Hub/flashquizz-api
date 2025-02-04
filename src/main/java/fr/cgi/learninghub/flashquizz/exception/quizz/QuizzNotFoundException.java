  package fr.cgi.learninghub.flashquizz.exception.quizz;

  import jakarta.ws.rs.WebApplicationException;
  import jakarta.ws.rs.core.Response;

  public class QuizzNotFoundException extends WebApplicationException {
    static final Response DEFAULT_RESPONSE = Response.status(Response.Status.NOT_FOUND)
            .entity("Quizz not found")
            .build();

    public QuizzNotFoundException() {
      super(DEFAULT_RESPONSE);
    }
  }
