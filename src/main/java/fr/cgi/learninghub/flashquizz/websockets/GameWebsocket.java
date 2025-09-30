package fr.cgi.learninghub.flashquizz.websockets;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.quarkus.hibernate.orm.PersistenceUnitExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.cgi.learninghub.flashquizz.constant.Field;
import fr.cgi.learninghub.flashquizz.entities.Game;
import fr.cgi.learninghub.flashquizz.helper.WebSocketHelper;
import fr.cgi.learninghub.flashquizz.resolver.HibernateSchemaTenantResolver;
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
  private final Map<String, Long> userByConnections = new ConcurrentHashMap<>();

  @Inject
  GameMessageDispatcher dispatcher;

  @Inject
  WebSocketHelper webSocketHelper;

  @Inject
  GameBroadcastAction gameBroadcastAction;

  @Inject
  GameService gameService;

  @Inject
  @PersistenceUnitExtension
  HibernateSchemaTenantResolver tenantResolver;

  private static final Logger log = LoggerFactory.getLogger(GameWebsocket.class);

  @OnOpen
  public void onOpen(WebSocketConnection conn, HandshakeRequest req) {
    log.debug("[Flashquizz::GameWebsocket::onOpen] New WebSocket connection opened: {}", conn.id());
    String code = conn.pathParam("code");
    String query = req.query();
    String externalId = webSocketHelper.extractQueryParam(query, Field.EXTERNAL_ID);

    // Enregistrer le tenant dès la connexion
    String currentTenant = tenantResolver.resolveTenantId();
    tenantResolver.registerTenantForGame(code, currentTenant);
    log.info("[Flashquizz::GameWebsocket::onOpen] Tenant registered for game {}: {}", code, currentTenant);

    connectionsByCode
            .computeIfAbsent(code, c -> new ConcurrentHashMap<>())
            .put(conn.id(), conn);

    Game game = gameService.getWebsocketGameByCode(code);
    if (game != null && game.getAuthorId().equals(externalId)) {
      authorConnections.put(code, conn);
      log.info("[Flashquizz::GameWebsocket::onOpen] Author connection registered for game {}", code);
    }
  }

  @OnClose
  public void onClose(WebSocketConnection conn) {
    log.debug("[Flashquizz::GameWebsocket::onClose] WebSocket connection closed: {}", conn.id());
    String code = conn.pathParam("code");
    Map<String, WebSocketConnection> map = connectionsByCode.get(code);
    if (map != null) {
      map.remove(conn.id());
      if (map.isEmpty()) {
        connectionsByCode.remove(code);
        // Nettoyer le cache du tenant si plus aucune connexion
        // Commenté car on veut garder le cache pour les reconnexions
        // tenantResolver.invalidateCache(code);
      }
    }

    unregisterUser(conn);

    WebSocketConnection authorConn = authorConnections.get(code);
    if (authorConn != null && authorConn.id().equals(conn.id())) {
      authorConnections.remove(code);
      log.info("[Flashquizz::GameWebsocket::onClose] Author connection removed for game {}", code);
    } else {
      gameBroadcastAction.broadcastGameState(conn);
    }
  }

  @OnTextMessage
  public void onTextMessage(WebSocketConnection connection, String message) {
    log.debug("[Flashquizz::GameWebsocket::onTextMessage] Received message on WebSocket connection {}: {}", connection.id(), message);
    dispatcher.handle(connection, message);
  }

  public Map<String, WebSocketConnection> getConnectionsForCode(String code) {
    return connectionsByCode.getOrDefault(code, Map.of());
  }

  public WebSocketConnection getAuthorConnection(String code) {
    return authorConnections.get(code);
  }

  public void registerUser(WebSocketConnection conn, Long gameUserId) {
    userByConnections.put(conn.id(), gameUserId);
  }

  public void unregisterUser(WebSocketConnection conn) {
    userByConnections.remove(conn.id());
  }

  public Long getUserIdFor(WebSocketConnection conn) {
    return userByConnections.get(conn.id());
  }
}