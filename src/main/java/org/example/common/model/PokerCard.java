package org.example.common.model;

import java.util.Objects;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PokerCard other = (PokerCard) o;
        return rank == other.rank && Objects.equals(suit, other.suit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(suit, rank);
    }
}
