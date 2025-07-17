package org.example.server.model;

import org.example.common.model.PokerCard;

import java.util.ArrayList;
import java.util.List;

public class PlayerGameData {
    private String username;
    private List<PokerCard> handCards = new ArrayList<>();
    private boolean isLandlord = false;
    private boolean hasPassed = false; // 是否本轮选择“不要”

    // 其他状态如是否出完牌等
}
