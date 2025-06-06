package fr.cgi.learninghub.flashquizz.websockets;

import io.quarkus.logging.Log;
import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.inject.Inject;

@WebSocket(path = "/code/{code}")  
public class GameWebsocket {
  public enum MessageType {USER_JOINED, USER_LEFT}

  @Inject
  WebSocketConnection connection;  

  @OnOpen(broadcast = true)       
  public void onOpen(WebSocketConnection connection) {
    Log.info("code: " + connection.pathParam("code"));
    Log.info("Connection opened, " + connection.id());
  }

  @OnClose
  public void onClose() {
    Log.info("Connection closed");
  }

  @OnTextMessage
  public void onTextMessage(String message) {
    Log.info("Received message: " + message);
    // Here you can handle the incoming message, e.g., broadcast it to other clients
    // For example, you could parse the message and send a response back
    connection.sendText("Echo: " + message); // Echoing back the received message
  }
}
