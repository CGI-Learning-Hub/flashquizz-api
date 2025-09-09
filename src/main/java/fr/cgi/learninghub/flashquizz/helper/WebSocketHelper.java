package fr.cgi.learninghub.flashquizz.helper;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.websockets.GameWebsocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.Map;

@ApplicationScoped
public class WebSocketHelper {

    @Inject
    GameWebsocket gameWebsocket;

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
            LogHelper.handleWebsocketFailure(
                WebSocketHelper.class.getSimpleName(), 
                "sendError", 
                "Échec de l'envoi du message d'erreur WebSocket", 
                e,
                new WebApplicationException("Erreur lors de l'envoi du message d'erreur", Response.Status.INTERNAL_SERVER_ERROR)
            );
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
        
        LogHelper.handleWebsocketFailure(
            WebSocketHelper.class.getSimpleName(), 
            "sendError", 
            "Erreur WebSocket détectée", 
            exception,
            new WebApplicationException("Erreur WebSocket: " + errorMessage, Response.Status.INTERNAL_SERVER_ERROR)
        );
        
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
        try {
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
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                WebSocketHelper.class.getSimpleName(), 
                "createErrorMessage", 
                "Échec de la création du message d'erreur JSON", 
                e,
                new WebApplicationException("Erreur lors de la création du message JSON", Response.Status.INTERNAL_SERVER_ERROR)
            );
            return "{\"type\":\"ERROR\",\"payload\":{\"message\":\"Erreur système\"}}";
        }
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
            LogHelper.handleWebsocketFailure(
                WebSocketHelper.class.getSimpleName(), 
                "sendMessage", 
                "Échec de l'envoi du message WebSocket", 
                e,
                new WebApplicationException("Erreur lors de l'envoi du message WebSocket", Response.Status.INTERNAL_SERVER_ERROR)
            );
        }
    }

    /**
     * Envoie un message en broadcast via WebSocket de manière sécurisée
     * @param connection La connexion WebSocket
     * @param message Le message à envoyer
     */
    public void sendBroadcastMessage(WebSocketConnection connection, String message) {
        if (connection == null || !connection.isOpen()) {
            return;
        }

        String code = connection.pathParam(Field.CODE);
        if (code == null) {
            return;
        }

        Map<String, WebSocketConnection> connectionsByIds = gameWebsocket.getConnectionsForCode(code);
        for (WebSocketConnection conn : connectionsByIds.values()) {
            if (!conn.isOpen()) {
                continue;
            }
            try {
                conn.sendTextAndAwait(message);
            } catch (Exception e) {
                LogHelper.handleWebsocketFailure(
                    WebSocketHelper.class.getSimpleName(),
                    "sendBroadcastMessage",
                    "Erreur lors de l'envoi à la connexion (ID: " + conn.id() + ")",
                    e,
                    new WebApplicationException(
                        "Erreur d'envoi à une connexion: " + e.getMessage(),
                        Response.Status.INTERNAL_SERVER_ERROR
                    )
                );
            }
        }
    }

    public void sendMessageToAuthor(WebSocketConnection connection, String message) {
        if (connection == null || !connection.isOpen()) {
            return;
        }

        String code = connection.pathParam(Field.CODE);
        if (code == null) {
            return;
        }

        WebSocketConnection authorConn = gameWebsocket.getAuthorConnection(code);

        if (authorConn == null || !authorConn.isOpen()) {
            return;
        }

        try {
            authorConn.sendTextAndAwait(message);
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                WebSocketHelper.class.getSimpleName(),
                "sendMessageToAuthor",
                "Erreur lors de l'envoi à l'auteur",
                e,
                new WebApplicationException(
                    "Erreur d'envoi à l'auteur: " + e.getMessage(),
                    Response.Status.INTERNAL_SERVER_ERROR
                )
            );
        }
    }

    public void broadcastByCode(String code, String message) {
        gameWebsocket.getConnectionsForCode(code).values().forEach(conn -> {
            try { conn.sendTextAndAwait(message); } catch (Exception e) { /* log only */ }
        });
    }

    public void sendToAuthorIfPresent(String code, String message) {
        WebSocketConnection author = gameWebsocket.getAuthorConnection(code);
        if (author != null) {
            try { author.sendTextAndAwait(message); } catch (Exception e) { /* log only */ }
        }
    }

    /**
     * Extrait un paramètre de requête depuis une chaîne de query
     * @param query La chaîne de requête
     * @param key La clé du paramètre à extraire
     * @return La valeur du paramètre ou null si non trouvé
     */
    public String extractQueryParam(String query, String key) {
        try {
            if (query == null || query.isEmpty()) return null;

            for (String param : query.split("&")) {
                String[] parts = param.split("=", 2);
                if (parts.length == 2 && parts[0].equals(key)) {
                    return parts[1];
                }
            }
            return null;
        } catch (Exception e) {
            LogHelper.handleWebsocketFailure(
                WebSocketHelper.class.getSimpleName(), 
                "extractQueryParam", 
                "Erreur lors de l'extraction du paramètre de requête", 
                e,
                new WebApplicationException("Erreur lors de l'extraction du paramètre de requête", Response.Status.BAD_REQUEST)
            );
            return null;
        }
    }
}