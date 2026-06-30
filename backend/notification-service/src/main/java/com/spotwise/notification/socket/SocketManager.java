package com.spotwise.notification.socket;

import io.socket.socketio.server.SocketIoSocket;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SocketManager {

    private final Map<UUID, SocketIoSocket> onlineUsers = new ConcurrentHashMap<>();

    public void register(UUID userId, SocketIoSocket socket) {
        onlineUsers.put(userId, socket);
    }

    public void unregister(UUID userId) {
        onlineUsers.remove(userId);
    }

    public boolean isOnline(UUID userId) {
        return onlineUsers.containsKey(userId);
    }

    public SocketIoSocket getSocket(UUID userId) {
        return onlineUsers.get(userId);
    }

    public void sendToUser(UUID userId, String event, Object... data) {
        SocketIoSocket socket = onlineUsers.get(userId);
        if (socket != null) {
            socket.send(event, data);
        }
    }
}
