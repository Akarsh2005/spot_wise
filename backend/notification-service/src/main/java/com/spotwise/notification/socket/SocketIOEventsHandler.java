package com.spotwise.notification.socket;

import com.spotwise.notification.config.JwtUtil;
import io.socket.socketio.server.SocketIoNamespace;
import io.socket.socketio.server.SocketIoServer;
import io.socket.socketio.server.SocketIoSocket;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class SocketIOEventsHandler {

    @Autowired
    private SocketIoServer socketIoServer;

    @Autowired
    private SocketManager socketManager;

    @Autowired
    private JwtUtil jwtUtil;

    @PostConstruct
    public void init() {
        SocketIoNamespace namespace = socketIoServer.namespace("/");

        namespace.on("connection", args -> {
            SocketIoSocket socket = (SocketIoSocket) args[0];

            String token = null;

            try {
                Method getAuthMethod = socket.getClass().getMethod("getAuth");
                Object authObj = getAuthMethod.invoke(socket);
                if (authObj != null) {
                    if (authObj instanceof org.json.JSONObject) {
                        token = ((org.json.JSONObject) authObj).optString("token");
                    } else if (authObj instanceof Map) {
                        token = (String) ((Map<?, ?>) authObj).get("token");
                    }
                }
            } catch (Exception e) {
                // Ignore reflection exception
            }

            if (token == null || token.isEmpty()) {
                Map<String, String> query = socket.getInitialQuery();
                if (query != null) {
                    token = query.get("token");
                }
            }

            if (token == null || token.isEmpty()) {
                Map<String, List<String>> headers = socket.getInitialHeaders();
                if (headers != null && headers.get("Authorization") != null) {
                    String authHeader = headers.get("Authorization").get(0);
                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        token = authHeader.substring(7);
                    }
                }
            }

            if (token == null || token.isEmpty() || !jwtUtil.validateToken(token)) {
                socket.disconnect(true);
                return;
            }

            final UUID userId = UUID.fromString(jwtUtil.getUserId(token));
            socketManager.register(userId, socket);

            socket.joinRoom(userId.toString());

            socket.on("join_chat", joinArgs -> {
                if (joinArgs != null && joinArgs.length > 0) {
                    String chatId = (String) joinArgs[0];
                    socket.joinRoom(chatId);
                }
            });

            socket.on("leave_chat", leaveArgs -> {
                if (leaveArgs != null && leaveArgs.length > 0) {
                    String chatId = (String) leaveArgs[0];
                    socket.leaveRoom(chatId);
                }
            });

            socket.on("typing", typingArgs -> {
                if (typingArgs != null && typingArgs.length > 0) {
                    Object data = typingArgs[0];
                    String chatId = getChatIdFromObject(data);
                    if (chatId != null) {
                        socket.broadcast(chatId, "typing", data);
                    }
                }
            });

            socket.on("stop_typing", stopArgs -> {
                if (stopArgs != null && stopArgs.length > 0) {
                    Object data = stopArgs[0];
                    String chatId = getChatIdFromObject(data);
                    if (chatId != null) {
                        socket.broadcast(chatId, "stop_typing", data);
                    }
                }
            });

            socket.on("disconnect", discArgs -> {
                socketManager.unregister(userId);
            });
        });
    }

    private String getChatIdFromObject(Object obj) {
        if (obj == null) return null;
        if (obj instanceof org.json.JSONObject) {
            return ((org.json.JSONObject) obj).optString("chatId");
        } else if (obj instanceof Map) {
            return (String) ((Map<?, ?>) obj).get("chatId");
        }
        return null;
    }
}
