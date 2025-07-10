package org.example.server.model;

import java.util.ArrayList;
import java.util.List;

public class GameRoom {
    //枚举类型定义游戏房间的三种状态
    public enum Status{
        WAITING, PLAYING, FINISHED
    }

    private String roomId;
    private String creator;
    private List<Player> players = new ArrayList<>();
    private Status status = Status.WAITING;

    //创建房间
    public GameRoom(String roomId, String creator){
        this.roomId = roomId;
        this.creator = creator;
        players.add(new Player(creator, 0, 0,true));
    }

    // Getters and Setters
    public String getRoomId() { return roomId; }
    public String getCreator() { return creator; }
    public List<Player> getPlayers() { return players; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public void addPlayer(Player player) {
        if (players.size() < 3) {
            players.add(player);
        }
    }

    public String getPlayersStr() {
        StringBuilder sb = new StringBuilder();
        for (Player player : players) {
            if (sb.length() > 0) sb.append(",");
            sb.append(player.getUsername());
        }
        return sb.toString();
    }
}
