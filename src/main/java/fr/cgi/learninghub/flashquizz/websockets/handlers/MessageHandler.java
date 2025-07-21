package fr.cgi.learninghub.flashquizz.websockets.handlers;

import fr.cgi.learninghub.flashquizz.constant.WebsocketType;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.json.JsonObject;

public interface MessageHandler {
    WebsocketType type();

    void handle(WebSocketConnection connection, JsonObject payload);
}