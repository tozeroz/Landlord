package org.example.server.model;

import org.example.common.model.PokerCard;

import java.util.List;

public class GameRoom {
    private String roomId;
    private List<PlayerGameData> players;
    private List<PokerCard> deck;           // 洗好的牌堆
    private List<PokerCard> landlordCards;  // 底牌3张
    private int currentPlayerIndex;         // 当前出牌者
    private List<PokerCard> lastPlayedCards;// 上一次出的牌
    private String lastPlayedBy;            // 上一次出牌的玩家名

    // 洗牌、发牌、判断合法出牌等方法
}
