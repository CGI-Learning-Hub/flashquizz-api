package fr.cgi.learninghub.flashquizz.helper;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ApplicationScoped
public class WebSocketHelper {

    private static final Logger log = LoggerFactory.getLogger(WebSocketHelper.class);

    /**
     * Envoie un message d'erreur standardisé via WebSocket
     * @param connection La connexion WebSocket
     * @param errorMessage Le message d'erreur
     * @param errorCode Code d'erreur optionnel
     */
    public void sendError(WebSocketConnection connection, String errorMessage, String errorCode) {
        try {
            String message = createErrorMessage(errorMessage, errorCode);
            sendMessage(connection, message);
        } catch (Exception e) {
            log.error("Failed to send error message: {}", e.getMessage(), e);
        }
    }

    /**
     * Envoie un message d'erreur standardisé via WebSocket (sans code d'erreur)
     * @param connection La connexion WebSocket
     * @param errorMessage Le message d'erreur
     */
    public void sendError(WebSocketConnection connection, String errorMessage) {
        sendError(connection, errorMessage, null);
    }

    /**
     * Envoie un message d'erreur basé sur une exception
     * @param connection La connexion WebSocket
     * @param exception L'exception à traiter
     * @param contextMessage Message de contexte optionnel
     */
    public void sendError(WebSocketConnection connection, Exception exception, String contextMessage) {
        String errorMessage = contextMessage != null 
            ? contextMessage + ": " + exception.getMessage() 
            : exception.getMessage();
        
        log.error("WebSocket error - {}", errorMessage, exception);
        sendError(connection, errorMessage);
    }

    /**
     * Envoie un message d'erreur basé sur une exception (sans contexte)
     * @param connection La connexion WebSocket
     * @param exception L'exception à traiter
     */
    public void sendError(WebSocketConnection connection, Exception exception) {
        sendError(connection, exception, null);
    }

    /**
     * Crée un message d'erreur JSON standardisé
     * @param errorMessage Le message d'erreur
     * @param errorCode Code d'erreur optionnel
     * @return Le message JSON sous forme de String
     */
    private String createErrorMessage(String errorMessage, String errorCode) {
        var payloadBuilder = Json.createObjectBuilder()
            .add(Field.MESSAGE, errorMessage);

        if (errorCode != null) {
            payloadBuilder.add(Field.CODE, errorCode);
        }

        return Json.createObjectBuilder()
            .add(Field.TYPE, WebsocketType.ERROR.name())
            .add(Field.PAYLOAD, payloadBuilder)
            .build()
            .toString();
    }

    /**
     * Envoie un message via WebSocket de manière sécurisée
     * @param connection La connexion WebSocket
     * @param message Le message à envoyer
     */
    public void sendMessage(WebSocketConnection connection, String message) {
        try {
            if (connection != null && connection.isOpen()) {
                connection.sendText(message).await().indefinitely();
            }
        } catch (Exception e) {
            log.error("Failed to send WebSocket message: {}", e.getMessage(), e);
        }
    }

    /**
     * Envoie un message en broadcast via WebSocket de manière sécurisée
     * @param connection La connexion WebSocket
     * @param message Le message à envoyer
     */
    public void sendBroadcastMessage(WebSocketConnection connection, String message) {
        try {
            if (connection != null && connection.isOpen()) {
                connection.broadcast().sendTextAndAwait(message);
            }
        } catch (Exception e) {
            log.error("Failed to broadcast WebSocket message: {}", e.getMessage(), e);
        }
    }
}