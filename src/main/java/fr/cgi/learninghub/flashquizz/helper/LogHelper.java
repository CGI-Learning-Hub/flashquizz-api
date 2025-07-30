package fr.cgi.learninghub.flashquizz.helper;

import io.smallrye.mutiny.CompositeException;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.WebApplicationException;
import org.jboss.logging.Logger;
import java.nio.channels.ClosedChannelException;

public class LogHelper {

    private static final Logger log = Logger.getLogger(LogHelper.class);

    public static <T> Uni<T> handleFailure(String className, String methodName, String message, Throwable err, WebApplicationException fallbackException) {
        log.error(String.format("[Flashquizz@%s::%s] %s: %s", className, methodName, message, err.getMessage()));
        return Uni.createFrom().failure(fallbackException);
    }

    public static void handleWebsocketFailure(
            String className,
            String methodName,
            String message,
            Throwable err,
            WebApplicationException fallbackException
    ) {
        Throwable t = err;
        while (t != null) {
            if (t instanceof ClosedChannelException) {
                log.debugf("[Flashquizz@%s::%s] ClosedChannel ignored: %s",
                        className, methodName, t.getMessage());
                return;
            }
            t = t.getCause();
        }

        if (err instanceof CompositeException) {
            CompositeException ce = (CompositeException) err;
            ce.getCauses().stream()
            .filter(cause -> {
                Throwable inner = cause;
                while (inner != null) {
                    if (inner instanceof ClosedChannelException) {
                        return false;
                    }
                    inner = inner.getCause();
                }
                return true;
            })
            .forEach(cause ->
                log.errorf("[Flashquizz@%s::%s] %s: %s",
                            className, methodName, message, cause.getMessage(), cause)
            );
            boolean hasNonClosed = ce.getCauses().stream().anyMatch(cause -> {
                Throwable inner = cause;
                while (inner != null) {
                    if (inner instanceof ClosedChannelException) {
                        return false;
                    }
                    inner = inner.getCause();
                }
                return true;
            });
            if (!hasNonClosed) {
                return;
            }
        }

        log.errorf("[Flashquizz@%s::%s] %s: %s",
                className, methodName, message, err.getMessage(), err);
        throw fallbackException;
    }
}
