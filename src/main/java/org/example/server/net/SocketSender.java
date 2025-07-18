package org.example.server.net;

import org.example.common.model.GameMessage;
import org.example.server.controller.RoomService;
import org.example.server.model.Player;
import org.example.server.model.Room;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SocketSender {
    static {//静态方法做断点确认：
        System.out.println("SocketSender 类被加载了，加载器：" + SocketSender.class.getClassLoader());
    }
    // 单例实例
    private static final SocketSender instance = new SocketSender();

    // 维护用户名 -> ClientHandler 的映射
    private final Map<String, ClientHandler> userHandlers = new ConcurrentHashMap<>();

    // 私有构造器，禁止外部new
    SocketSender() {}

    // 获取单例实例
    public static SocketSender getInstance() {
        return instance;
    }

    // 用户注册：ClientHandler登录成功后调用
    public void registerUser(String username, ClientHandler handler) {
        userHandlers.put(username, handler);
    }

    // 用户注销：断开连接或退出时调用
    public void unregisterUser(String username) {
        userHandlers.remove(username);
    }

    // 单独发送消息给指定用户
    public void sendToUser(String username, GameMessage msg) {
        System.out.println("当前在线用户连接：" + userHandlers.keySet());
        if (username == null) {
            System.err.println("[SocketSender] sendToUser 失败：用户名为 null！");
            return;
        }
        ClientHandler handler = userHandlers.get(username);
        if (handler != null) {
            handler.send(msg);
        }else {
            System.err.println("找不到用户连接：" + username);
        }
    }
    public void sendToOther(String roomId, String username1,String username2, RoomService roomService, GameMessage msg) {
        if (username1 == null || username2 == null) {
            System.err.println("[SocketSender] sendToUser 失败：用户名为 null！");
            return;
        }
        Room room = roomService.getRoom(roomId);
        if (room == null) return;
        for (Player p : room.getPlayers()) {
            if (!p.getUsername().equals(username1) && !p.getUsername().equals(username2)) {
                sendToUser(p.getUsername(), msg);
            }
        }
    }
    // 房间内广播消息给所有玩家
    public void broadcastToRoom(String roomId, RoomService roomService, GameMessage msg) {
        Room room = roomService.getRoom(roomId);
        if (room == null) return;
        for (Player p : room.getPlayers()) {
            sendToUser(p.getUsername(), msg);
        }
    }

    // 房间内广播消息给除某用户外的所有玩家
    public void broadcastToRoomExcept(String roomId, String exceptUsername,RoomService roomService, GameMessage msg) {
        Room room = roomService.getRoom(roomId);
        if (room == null) return;
        for (Player p : room.getPlayers()) {
            if (!p.getUsername().equals(exceptUsername)) {
                sendToUser(p.getUsername(), msg);
            }
        }
    }
}
