package fr.cgi.learninghub.flashquizz.helper;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.WebApplicationException;
import org.jboss.logging.Logger;

public class LogHelper {

    private static final Logger log = Logger.getLogger(LogHelper.class);

    public static <T> Uni<T> handleFailure(String className, String methodName, String message, Throwable err, WebApplicationException fallbackException) {
        log.error(String.format("[Flashquizz@%s::%s] %s: %s", className, methodName, message, err.getMessage()));
        return Uni.createFrom().failure(fallbackException);
    }

    public static void handleWebsocketFailure(String className,
                                     String methodName,
                                     String message,
                                     Throwable err,
                                     WebApplicationException fallbackException) {
        log.errorf("[Flashquizz@%s::%s] %s: %s",
                   className, methodName, message, err.getMessage(), err);
        throw fallbackException;
    }
}
