package org.example.server.dao;

import org.example.server.model.GameRoom;
import org.example.server.model.Player;
import org.example.server.model.User;

public interface MainDAO {
    //玩家相关操作
    boolean createPlayer(String username, String password);//创建玩家
    User getPlayer(String username);//获取玩家信息
    boolean updatePlayer(String username, boolean online);//更新玩家上线状态

    //房间相关操作
    GameRoom createRoom(String roomId, String creator);//创建游戏房间
    GameRoom getRoom(String roomId);//获取游戏房间信息
    boolean joinRoom(String roomId, Player player);//玩家加入房间
    boolean leaveRoom(String roomId, String player);//玩家离开房间
    boolean updateRoomStatus(String roomId, GameRoom.Status status);//更新房间状态

    //游戏记录
    void saveGameResult(String roomId, String winner, int score);//保存游戏结果

}
