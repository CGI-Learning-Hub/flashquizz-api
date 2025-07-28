package fr.cgi.learninghub.flashquizz.websockets;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jboss.logging.Logger;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.service.GameService;
import fr.cgi.learninghub.flashquizz.websockets.actions.GameBroadcastAction;
import io.quarkus.websockets.next.HandshakeRequest;
import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;


@ApplicationScoped
@WebSocket(path = "/code/{code}")  
public class GameWebsocket {

  Map<String, Map<String, WebSocketConnection>> connectionsByCode = new ConcurrentHashMap<>();

  Map<String, WebSocketConnection> authorConnections = new ConcurrentHashMap<>();

  @Inject
  WebSocketConnection connection;

  @Inject
  GameMessageDispatcher dispatcher;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameService gameService;

  private static final Logger log = Logger.getLogger(WebSocketHelper.class);


  @OnOpen
  public void onOpen(WebSocketConnection conn, HandshakeRequest req) {
    String code = conn.pathParam("code");
    String query = req.query();

    String externalId = webSocketHelper.extractQueryParam(query, Field.EXTERNAL_ID);

    connectionsByCode
      .computeIfAbsent(code, c -> new ConcurrentHashMap<>())
      .put(conn.id(), conn);
    
    Game game = gameService.getWebsocketGameByCode(code);
    if (game != null && game.getAuthorId().equals(externalId)) {
      authorConnections.put(code, conn);
    }
  }

  @OnClose
  public void onClose(WebSocketConnection conn) {
    String code = conn.pathParam("code");
    var map = connectionsByCode.get(code);
    if (map != null) {
        map.remove(conn.id());
        if (map.isEmpty()) {
          connectionsByCode.remove(code);
        }
    }

    WebSocketConnection authorConn = authorConnections.get(code);
    if (authorConn != null && authorConn.id().equals(conn.id())) {
      authorConnections.remove(code);
    }

    gameBroadcastAction.broadcastGameState(connection);
  }

  @OnTextMessage
  public void onTextMessage(String message) {
    dispatcher.handle(connection, message);
  }

  public Map<String, WebSocketConnection> getConnectionsForCode(String code) {
    return connectionsByCode.getOrDefault(code, Map.of());
  }

  public WebSocketConnection getAuthorConnection(String code) {
    return authorConnections.get(code);
  }
}
