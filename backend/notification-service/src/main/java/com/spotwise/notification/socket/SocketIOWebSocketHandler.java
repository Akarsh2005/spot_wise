package com.spotwise.notification.socket;

import io.socket.engineio.server.EngineIoServer;
import io.socket.engineio.server.EngineIoWebSocket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class SocketIOWebSocketHandler implements WebSocketHandler, HandshakeInterceptor {

    @Autowired
    private EngineIoServer engineIoServer;

    private static final String ATTRIBUTE_BRIDGE = "engineIo.bridge";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {
        attributes.put("engineIo.query", request.getURI().getQuery());
        
        Map<String, List<String>> headers = new HashMap<>(request.getHeaders());
        attributes.put("engineIo.headers", headers);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String queryStr = (String) session.getAttributes().get("engineIo.query");
        Map<String, String> query = parseQueryString(queryStr);
        @SuppressWarnings("unchecked")
        Map<String, List<String>> headers = (Map<String, List<String>>) session.getAttributes().get("engineIo.headers");

        EngineIoSpringWebSocket bridge = new EngineIoSpringWebSocket(session, query, headers);
        session.getAttributes().put(ATTRIBUTE_BRIDGE, bridge);
        
        engineIoServer.handleWebSocket(bridge);
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        EngineIoSpringWebSocket bridge = (EngineIoSpringWebSocket) session.getAttributes().get(ATTRIBUTE_BRIDGE);
        if (bridge != null) {
            if (message instanceof TextMessage) {
                bridge.emit("message", ((TextMessage) message).getPayload());
            } else if (message instanceof BinaryMessage) {
                bridge.emit("message", ((BinaryMessage) message).getPayload().array());
            }
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        EngineIoSpringWebSocket bridge = (EngineIoSpringWebSocket) session.getAttributes().get(ATTRIBUTE_BRIDGE);
        if (bridge != null) {
            bridge.emit("error", exception.getMessage(), exception);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        EngineIoSpringWebSocket bridge = (EngineIoSpringWebSocket) session.getAttributes().get(ATTRIBUTE_BRIDGE);
        if (bridge != null) {
            bridge.emit("close");
        }
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    private static Map<String, String> parseQueryString(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.isEmpty()) return params;
        for (String param : query.split("&")) {
            String[] entry = param.split("=", 2);
            if (entry.length > 1) {
                params.put(entry[0], entry[1]);
            } else {
                params.put(entry[0], "");
            }
        }
        return params;
    }

    private static final class EngineIoSpringWebSocket extends EngineIoWebSocket {
        private final WebSocketSession session;
        private final Map<String, String> query;
        private final Map<String, List<String>> headers;

        EngineIoSpringWebSocket(WebSocketSession session, Map<String, String> query, Map<String, List<String>> headers) {
            this.session = session;
            this.query = query;
            this.headers = headers;
        }

        @Override
        public Map<String, String> getQuery() {
            return query;
        }

        @Override
        public Map<String, List<String>> getConnectionHeaders() {
            return headers;
        }

        @Override
        public void write(String message) throws IOException {
            session.sendMessage(new TextMessage(message));
        }

        @Override
        public void write(byte[] message) throws IOException {
            session.sendMessage(new BinaryMessage(message));
        }

        @Override
        public void close() {
            try {
                session.close();
            } catch (IOException e) {
                // ignore
            }
        }
    }
}
