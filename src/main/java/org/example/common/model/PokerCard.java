package org.example.common.model;

public class PokerCard {
    private String suit;   // 花色 ♠ ♥ ♦ ♣ 或者 null（王）
    private int rank;      // 点数 3~15（3-10,J=11,Q=12,K=13,A=14,2=15），大小王可用 16, 17 表示
    private String imagePath; // 图片路径，比如 "/cards/heart_3.png"

    public PokerCard(String suit, int rank, String imagePath) {
        this.suit = suit;
        this.rank = rank;
        this.imagePath = imagePath;
    }

    public String getSuit() {
        return suit;
    }

    public int getRank() {
        return rank;
    }

    public String getImagePath() {
        return imagePath;
    }

    @Override
    public String toString() {
        return suit + rank;
    }
}
