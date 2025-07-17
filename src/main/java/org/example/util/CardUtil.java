package org.example.util;

import org.example.common.model.PokerCard;
import org.example.server.model.Player;
import org.example.server.model.Room;

import java.util.*;

public class CardUtil {
    private static final String[] SUITS = {"Club", "Diamond", "Heart", "Spade"};
    private static final int[] RANKS ={
            3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15,
    };

    //一副牌的模型
    public static List<PokerCard> creatDeck(){
        List<PokerCard> deck = new ArrayList<PokerCard>();

        for(String suit : SUITS){
            for(int rank : RANKS){
                String cardName = suit + rank;
                String cardPath = "/poker/" + cardName + ".png";
                deck.add(new PokerCard(suit, rank, cardPath));
            }
        }

        //加入大小王
        deck.add(new PokerCard("Joker", 17, "/poker/JOKER-A.png"));
        deck.add(new PokerCard("Joker", 16, "/poker/JOKER-B.png"));

        return deck;
    }

    //洗牌
    public static void shuffleDesk(List<PokerCard> desk){
        Collections.shuffle(desk);
    }

    //发牌给房间内的玩家，返回每个玩家手牌的映射（用户名 -> 手牌列表）
    public static Map<String, List<PokerCard>> dealCards(Room room){
        //创建并洗牌
        List<PokerCard> deck = creatDeck();
        shuffleDesk(deck);

        //为每个玩家发十七张牌
        Map<String, List<PokerCard>> playerCards = new HashMap<String, List<PokerCard>>();
        List<Player> players = room.getPlayers();

        int cardIdex = 0;
        for(Player player : players){
            List<PokerCard> hand = new ArrayList<>();
            System.out.println("发给 " + player + " 的牌：");
            for(int i = 0; i < 17; i ++){
                System.out.println("  " + deck.get(cardIdex));
                hand.add(deck.get(cardIdex));
                cardIdex ++;
            }
            playerCards.put(player.getUsername(), hand);
        }

        //剩余三张为底牌
        List<PokerCard> bottomCards = deck.subList(51, 54);
        room.setBottomCards(bottomCards);

        return playerCards;
    }
}
