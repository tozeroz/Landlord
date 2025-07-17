package org.example.server.controller;

import org.example.common.constant.KeyType;
import org.example.common.model.PokerCard;
import org.example.server.model.Player;
import org.example.server.model.Room;
import org.example.util.CardUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RoomService {
    private static final Map<String, Room> rooms = new ConcurrentHashMap<>();// roomId -> Room

    public Room createRoom(String hostUsername) {
        String roomId = generateRoomId();
        Room room = new Room(roomId, hostUsername);
        rooms.put(roomId, room);
        return room;
    }

    private String generateRoomId() {
        String id;
        do {
            id = String.valueOf((int)(Math.random() * 900000) + 100000); // 6位数
        } while (rooms.containsKey(id));
        return id;// 六位随机房间号
    }

    public Room getRoom(String roomId){
        return rooms.get(roomId);
    }

    public boolean joinRoom(String roomId,String username){
        Room room  = rooms.get(roomId);
        if(room == null || room.isFull() || room.contains(username)){
            return false;
        }
        return room.addPlayer(username);
    }
   // 返回当前类中所有房间对象的集合
    public Collection<Room> getAllRooms(){
        return rooms.values();
    }

    public boolean isHost(String roomId, String username) {
        Room room = rooms.get(roomId);
        if(room != null && room.getHostUsername().equals(username)){
            return true;
        }
        return false;
    }
//将房间（由 roomId 标识）中的所有玩家信息，转换成一个用于传输的 List<Map<String, Object>> 格式，用于发消息回客户端。
    public List<Map<String, Object>> getPlayerListMap(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) return List.of();

        return room.getPlayers().stream().map(player -> {
            Map<String, Object> map = new HashMap<>();
            map.put("username", player.getUsername());
            return map;
        }).toList();
    }

    public void removeRoom(String roomId) {
        rooms.remove(roomId);
    }

    public void removePlayer(String roomId, String username) {
        Room room = rooms.get(roomId);
        if (room != null) {
            room.removePlayer(username);
        }
    }

    //标记该房间中的该用户准备好
    public void setUserReady(String roomId, String username, String role_name){
        Room room = rooms.get(roomId);
        room.setReady(username, true);
        room.setUserRole(username, role_name);
    }

    //是否都准备好
    public boolean isAllReady(String roomId){
        Room room = rooms.get(roomId);
        return room.getReadyCount() == 3;
    }

    public List<Map<String, Object>> getAllPlayersUser(String roomId){
        Room room = rooms.get(roomId);
        if (room == null) return List.of();

        return room.getPlayers().stream().map(player -> {
            Map<String, Object> map = new HashMap<>();
            map.put(KeyType.USERNAME, player.getUsername());
            map.put(KeyType.READY, player.isReady());
            map.put(KeyType.ROLENAME, player.getRole());
            map.put(KeyType.MONEY,  player.getMoney());
            map.put(KeyType.HAND_COUNT, 17);
            return map;
        }).toList();
    }

    public List<String> getAllPlayersUsernames(String roomId) {
        Room room = rooms.get(roomId);
        if (room == null) return List.of();

        return room.getPlayers().stream()
                .map(Player::getUsername)
                .toList();
    }

    public void cancelUserReady(String roomId, String username, String roleName) {
        Room room = rooms.get(roomId);
        room.setReady(username, false);
        room.setUserRole(username, roleName);
    }

    //将用户名排序
    public List<String> getOrderedPlayers(String roomId, String currentUsername){
        Room room = rooms.get(roomId);
        if(room == null)  return List.of();//房间不存在就返回空列表

        List<Player> players = room.getPlayers();
        int size = players.size();
        if(size != 3){
            return List.of();
        }

        //寻找当前玩家索引
        int currentIndex = -1;
        for(int i = 0; i < size; i++){
            if(players.get(i).getUsername().equals(currentUsername)){
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) {
            return List.of(); // 当前玩家不在房间
        }

        // 计算顺时针顺序：自己 -> 下家 -> 上家
        List<String> orderedPlayers = new ArrayList<>(3);

        // 自己（当前玩家）
        orderedPlayers.add(currentUsername);

        // 下家（顺时针下一个）
        int nextIndex = (currentIndex + 1) % size;
        orderedPlayers.add(players.get(nextIndex).getUsername());

        // 上家（顺时针上家，即跳过当前玩家的下一个）
        int prevIndex = (currentIndex + 2) % size;
        orderedPlayers.add(players.get(prevIndex).getUsername());

        return orderedPlayers;
    }

    //调用CardUtil的发牌功能
    public Map<String, List<PokerCard>> dealCards(String roomId){
        Room room = rooms.get(roomId);
        if(room == null || room.getPlayers().size() != 3){
            return null;
        }

        //使用CardUtil发牌
        return CardUtil.dealCards(room);
    }

    public String getNextPlayerUsername(Room room, String currentPlayer){
        List<String> players = room.getPlayerList(); // 假设为 ["p1", "p2", "p3"]
        int index = players.indexOf(currentPlayer);
        if (index == -1) return null; // 安全处理

        // 顺时针转动，取下一个玩家
        int nextIndex = (index + 1) % players.size();
        return players.get(nextIndex);
    }
//    public void playCards(String roomId, String username, PokerCard card){
//        Room room = rooms.get(roomId);
//        if (room == null) return;
//
//        Player currentPlayer = room.getPlayer(username);
//        if (!room.isCurrentPlayer(currentPlayer)) {
//            // 非轮到你出牌
//            sender(currentPlayer, "还没轮到你出牌！");
//            return;
//        }
//
//        if (!CardTypeEvaluator.isValidPlay(cards, room.getLastPlay())) {
//            NotificationService.notify(currentPlayer, "出牌不合法！");
//            return;
//        }
//
//        currentPlayer.removeCards(cards);
//        room.setLastPlay(cards);
//        room.nextTurn(); // 轮到下一家
//
//        // 构造广播消息
//        GameMessage msg = new GameMessage();
//        msg.setType(MessageType.BROADCAST_PLAY);
//        msg.getData().put(KeyType.USER_ID, userId);
//        msg.getData().put(KeyType.CARD_LIST, cards);
//        msg.getData().put(KeyType.NEXT_PLAYER_ID, room.getCurrentPlayer().getUserId());
//
//        // 广播给所有玩家
//        room.broadcast(msg);
//    }
}
