package org.example.common.constant;

public enum CardType {
    INVALID,       // 非法牌型
    SINGLE,        // 单张
    PAIR,          // 一对
    TRIPLE_WITH_SINGLE, // 三带一
    TRIPLE_WITH_PAIR,   // 三带一对
    STRAIGHT,      // 顺子（>=5张连续单张）
    DOUBLE_SEQUENCE, // 连对（>=3组连续对子）
    TRIPLE_SEQUENCE, // 飞机（连续三张）
    BOMB,          // 炸弹
    JOKER_BOMB     // 王炸
}
