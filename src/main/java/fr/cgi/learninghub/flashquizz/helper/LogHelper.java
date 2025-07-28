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
        // 1) Si c'est un ClosedChannelException, on ignore
        if (err instanceof ClosedChannelException) {
            log.debugf("[Flashquizz@%s::%s] ClosedChannel ignored: %s",
                       className, methodName, err.getMessage());
            return;
        }

        // 2) Si c'est un CompositeException, on filtre les ClosedChannel et on gère les autres
        if (err instanceof CompositeException) {
            CompositeException ce = (CompositeException) err;
            // loggue chaque cause non‑fermée
            ce.getCauses().stream()
              .filter(cause -> !(cause instanceof ClosedChannelException))
              .forEach(cause ->
                  log.errorf("[Flashquizz@%s::%s] %s: %s",
                             className, methodName, message, cause.getMessage(), cause)
              );
            // si toutes les causes étaient des ClosedChannel, on arrête là
            boolean hasNonClosed = ce.getCauses().stream()
                                     .anyMatch(cause -> !(cause instanceof ClosedChannelException));
            if (!hasNonClosed) {
                return;
            }
            // sinon on continue pour remonter l'erreur globale
        }

        // 3) Pour les autres exceptions, on loggue en ERROR et on throw
        log.errorf("[Flashquizz@%s::%s] %s: %s",
                   className, methodName, message, err.getMessage(), err);
        throw fallbackException;
    }
}
