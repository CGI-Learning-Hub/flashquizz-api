package fr.cgi.learninghub.flashquizz.websockets;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.websockets.actions.MessageAction;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;

import java.io.StringReader;
import java.util.Optional;

@ApplicationScoped
public class GameMessageDispatcher {
    
    @Inject
    Instance<MessageAction> handlerInstances;
    
    @Inject
    WebSocketHelper webSocketHelper;

    // Tous les messages sont composé d'un type et d'un payload
    public void handle(WebSocketConnection connection, String rawMessage) {
        try (JsonReader reader = Json.createReader(new StringReader(rawMessage))) {
            JsonObject json = reader.readObject();
            String typeStr = json.getString(Field.TYPE);
            JsonObject payload = json.getJsonObject(Field.PAYLOAD);
            WebsocketType type = WebsocketType.valueOf(typeStr.toUpperCase());

            Optional<MessageAction> handlerOpt = handlerInstances.stream()
                    .filter(h -> h.type() == type)
                    .findFirst();

            if (handlerOpt.isPresent()) {
                // on exécute le handle en fonction du type
                handlerOpt.get().handle(connection, payload);
            } else {
                webSocketHelper.sendError(connection, "Unknown message type: " + type);
            }
        } catch (IllegalArgumentException e) {
            webSocketHelper.sendError(connection, "Unknown message type");
        } catch (Exception e) {
            webSocketHelper.sendError(connection, "Invalid message format");
        }
    }
}