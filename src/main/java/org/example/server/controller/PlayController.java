package org.example.server.controller;

import org.example.client.gui.GamePanel;
import org.example.common.constant.CardType;
import org.example.common.model.CardTypeEvaluator;
import org.example.common.model.PokerCard;

import javax.smartcardio.Card;
import java.util.List;

public class PlayController {
    private final GamePanel gamePanel;

//    //最后出的牌，排序，用户
//    private List<PokerCard> lastPlayedCards;
//    private CardType lastCardType;
//    private String lastPlayer;

    public PlayController(GamePanel gamePanel){
        this.gamePanel = gamePanel;
    }

    //玩家尝试出牌
    public boolean tryPlayCards(String player, List<PokerCard> selectedCards){
        //判断是否选牌
        if(selectedCards == null || selectedCards.isEmpty()){
            gamePanel.setStatusLabel("请选择你要出的牌！");
            return false;
        }

        // 判断牌型是否合法
        CardType currentType = CardTypeEvaluator.evaluate(selectedCards);
        System.out.println("判断牌型为：" + currentType);
        if (currentType == CardType.INVALID) {
            gamePanel.setStatusLabel("出牌类型不合理，请重试！");
            return false;
        }

        List<PokerCard> lastPlayedCards = gamePanel.getLastPlayedCards();
        String lastPlayer = gamePanel.getLastPlayerName();
        boolean isNewRound = gamePanel.isNewRound();

        // 如果不是自己主导的新一轮，需要能大过上一轮
        if (lastPlayer != null && !lastPlayer.isEmpty() && !player.equals(lastPlayer) && !isNewRound) {
            if (!CardTypeEvaluator.canBeat(lastPlayedCards, selectedCards)) {
                gamePanel.setStatusLabel("你的牌不够大！");
                return false;
            }
        }

        //合法出牌
        gamePanel.updateLastPlayedCards(selectedCards, player, isNewRound);

        return true;
    }

    // 新一轮出牌（如上家不要），重置记录
    public void resetPlayRound(String currentPlayer) {
//        lastPlayedCards = null;
//        lastCardType = null;
//        lastPlayer = currentPlayer;
        gamePanel.setNewRound(true);
    }
}
