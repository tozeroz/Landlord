package org.example.server.model;

import org.example.common.constant.CardType;
import org.example.common.model.PokerCard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//	管理当前出牌玩家、轮换顺序
public class Room {
    private final String roomId;           // 房间编号
    private final String hostUsername;     // 房主（第一个创建者）
    private final List<Player> players;    // 当前房间的玩家列表（最多3人）
    private List<PokerCard> bottomCards;   //房间底牌
    private String landlordName;            //当局地主
    private Map<String, List<PokerCard>> playerCardMap = new HashMap<>();

    private String currentPlayerId; // 当前轮到哪个玩家出牌

    private boolean newRound;// 当前出牌轮次是否是新一轮
    private List<PokerCard> lastPlayedCards; // 上一次出的牌
    private CardType lastCardType;// 上一次出的牌型
    private String lastPlayer;  // 上一次出牌玩家
    private int passCount = 0; // 记录连续PASS的次数

    public Room(String roomId, String hostUsername) {
        this.roomId = roomId;
        this.hostUsername = hostUsername;
        this.players = new ArrayList<>();
        this.players.add(new Player(hostUsername)); // 创建者作为首个玩家加入
    }

    public String getRoomId() {
        return roomId;
    }

    public String getHostUsername() {
        return hostUsername;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public boolean isFull() {
        return players.size() >= 3;
    }

    public boolean addPlayer(String username) {
        if (isFull()) return false;
        players.add(new Player(username));
        return true;
    }

    public void removePlayer(String username) {
        players.removeIf(player -> player.getUsername().equals(username));
    }

    public boolean contains(String username) {
        return players.stream().anyMatch(p -> p.getUsername().equals(username));
    }

    public Player getPlayerByUsername(String username){
        return players.stream()
                .filter(p-> p.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
    public void setReady(String username, boolean b) {
        if(contains(username)){
            Player player = getPlayerByUsername(username);
            player.setReady(b);
        }
    }

    public void setUserRole(String username, String roleName) {
        if(contains(username)){
            Player player = getPlayerByUsername(username);
            player.setRole(roleName);
        }
    }

    public int getReadyCount() {
        int count = 0;
        for (Player p : players) {
            if (p.isReady()) count++;
        }
        return count;
    }

    public void setBottomCards(List<PokerCard> bottomCards) {
        this.bottomCards = bottomCards;
    }

    public void setLandlord(String username) {
        this.landlordName = username;
    }
    public String getLandlordName() {
        return landlordName;
    }

    public List<PokerCard> getBottomCards() {
        return bottomCards;
    }

    //设置玩家的手牌
    public void setPlayerCards(String username, List<PokerCard> cards) {
        playerCardMap.put(username, cards);
    }

    // 获取某个玩家的手牌
    public List<PokerCard> getPlayerCards(String username) {
        return playerCardMap.get(username);
    }

    public void playCards(String username, List<PokerCard> playedCards) {
        List<PokerCard> hand = getPlayerCards(username);
        if (hand != null) {
            hand.removeAll(playedCards);
        }
    }


    // 获取所有手牌映射
    public Map<String, List<PokerCard>> getAllPlayerCards() {
        return playerCardMap;
    }

    //获取某个玩家
    public Player getPlayer(String username) {
        if (contains(username)) return getPlayerByUsername(username);
        else{
            System.out.println("Player " + username + " not found");
            return null;
    }}

    public synchronized void setCurrentPlayer(String playerId) {
        this.currentPlayerId = playerId;
    }

    public synchronized String getCurrentPlayer() {
        return currentPlayerId;
    }

    public boolean isNewRound() {
        return newRound;
    }

    public void setNewRound(boolean newRound) {
        this.newRound = newRound;
    }

    public List<PokerCard> getLastPlayedCards() {
        return lastPlayedCards;
    }

    public void setLastPlayedCards(List<PokerCard> lastPlayedCards) {
        this.lastPlayedCards = lastPlayedCards;
    }

    public CardType getLastCardType() {
        return lastCardType;
    }

    public void setLastCardType(CardType lastCardType) {
        this.lastCardType = lastCardType;
    }

    public String getLastPlayer() {
        return lastPlayer;
    }

    public void setLastPlayer(String lastPlayer) {
        this.lastPlayer = lastPlayer;
    }
    public List<String> getPlayerList(){
        return players.stream()
                .map(Player::getUsername)
                .collect(Collectors.toList());
    }

    public void incrementPassCount() {
        passCount++;
    }

    public void resetPassCount() {
        passCount = 0;
    }

    public int getPassCount() {
        return passCount;
    }

    // 检查是否需要开始新回合
    public boolean shouldStartNewRound() {
        return passCount >= 2;
    }

    //  按原顺序拿到所有玩家名字
    public List<String> getPlayerNames() {
        return players.stream()
                .map(Player::getUsername)
                .collect(Collectors.toList());
    }

    // 2拿到 “玩家名 -> 角色” 的映射
    public Map<String, String> getPlayerRoles() {
        return players.stream()
                .collect(Collectors.toMap(Player::getUsername, Player::getRole));
    }
}
