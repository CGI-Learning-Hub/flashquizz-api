package fr.cgi.learninghub.flashquizz.helper;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.WebApplicationException;
import java.util.function.Function;

/**
 * Helper for capturing and transforming errors in a recoverWithUni.
 */
public class UniFailureHelper {

    /**
     * Returns a function to use in recoverWithUni.
     * If the error is an instance of WebApplicationException, it is propagated as is.
     * Otherwise, the error is logged via LogHelper.handleFailure and wrapped in the fallbackException.
     *
     * @param className         name of the calling class
     * @param methodName        name of the calling method
     * @param message           message to be logged
     * @param fallbackException fallback exception to be used for unexpected errors
     * @param <T>               type of the item emitted by the Uni
     * @return a function that can be used in recoverWithUni
     */
    public static <T> Function<Throwable, Uni<? extends T>> recoverFailureWithLog(
            String className,
            String methodName,
            String message,
            WebApplicationException fallbackException) {
        return err -> {
            if (err instanceof WebApplicationException) {
                return Uni.createFrom().failure(err);
            }
            return LogHelper.handleFailure(className, methodName, message, err, fallbackException);
        };
    }
}

