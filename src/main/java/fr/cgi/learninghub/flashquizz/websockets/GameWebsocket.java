package fr.cgi.learninghub.flashquizz.websockets;

import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;

@SessionScoped
@WebSocket(path = "/code/{code}")  
public class GameWebsocket {

  @Inject
  WebSocketConnection connection;

  @Inject
  GameMessageDispatcher dispatcher;

  @OnOpen(broadcast = true)       
  public void onOpen(WebSocketConnection connection) {
    // si author -> renvoyer les infos de la partie
  }

  @OnClose
  public void onClose() {

  }

  @OnTextMessage
  public void onTextMessage(String message) {
    dispatcher.handle(connection, message);
  }
}
