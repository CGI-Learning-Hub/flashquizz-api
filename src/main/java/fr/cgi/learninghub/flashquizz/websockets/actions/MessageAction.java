package fr.cgi.learninghub.flashquizz.websockets.actions;

import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.json.JsonObject;

public interface MessageAction {
    WebsocketType type();

    void handle(WebSocketConnection connection, JsonObject payload);
}