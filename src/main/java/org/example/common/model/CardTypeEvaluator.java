package org.example.common.model;

import org.example.common.constant.CardType;

import java.util.*;
import java.util.stream.Collectors;

public class CardTypeEvaluator {

    //判断传入的牌组牌型
    public static CardType evaluate(List<PokerCard> cards){
        if(cards == null || cards.isEmpty()) return CardType.INVALID;

        //按点数排序手牌
        Collections.sort(cards, (c1, c2) ->{
            //点数排序
            int rankCompare = Integer.compare(c1.getRank(), c2.getRank());
            if(rankCompare != 0){
                return rankCompare;
            }

            //点数相同的按花色排序
            String[] suitOrder = {"Club", "Diamond", "Heart", "Spade"};
            int suit1Index = indexOf(suitOrder, c1.getSuit());
            int suit2Index = indexOf(suitOrder, c2.getSuit());
            return Integer.compare(suit1Index, suit2Index);
        });
        int size = cards.size();

        //王炸
        if(size == 2 && isJokerBomb(cards)) return CardType.JOKER_BOMB;

        // 炸弹
        if (size == 4 && isBomb(cards)) return CardType.BOMB;

        // 单张
        if (size == 1) return CardType.SINGLE;

        // 对子
        if (size == 2 && isPair(cards)) return CardType.PAIR;


        // 三带一
        if (size == 4 && isTripleWithSingle(cards)) return CardType.TRIPLE_WITH_SINGLE;

        // 三带一对
        if (size == 5 && isTripleWithPair(cards)) return CardType.TRIPLE_WITH_PAIR;

        // 顺子
        if (size >= 5 && isStraight(cards)) return CardType.STRAIGHT;

        // 连对
        if (size >= 6 && isDoubleSequence(cards)) return CardType.DOUBLE_SEQUENCE;

        // 飞机
        if (size >= 6 && isTripleSequence(cards)) return CardType.TRIPLE_SEQUENCE;

        return CardType.INVALID;
    }
    // 辅助方法：获取元素在数组中的索引
    private static int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return -1;
    }

    private static boolean isJokerBomb(List<PokerCard> cards){
        return cards.stream()
                .allMatch(c -> c.getSuit()
                        .equals("Joker"));
    }

    private static boolean isBomb(List<PokerCard> cards){
        return cards.stream()//把List变成流
                .map(PokerCard::getRank)//把每张牌映射成它的点数
                .distinct()//去掉重复的点数
                .count() == 1;//不重复的牌有几种
    }

    private static boolean isPair(List<PokerCard> cards){
        return cards.get(0)
                .getRank()
                == cards.get(1).getRank()
                == true;
    }
    private static boolean isTripleWithSingle(List<PokerCard> cards){
         Map<Integer, Long> map = countRanks(cards); // 统计每种点数出现次数
        return map.containsValue(3L)
                && map.containsValue(1L)
                == true;
    }
    private static boolean isTripleWithPair(List<PokerCard> cards){
        Map<Integer, Long> map = countRanks(cards);
        return map.containsValue(3L) && map.containsValue(2L);
    }
    private static boolean isStraight(List<PokerCard> cards){
        List<Integer> ranks = getSortedRanks(cards);//按顺序排列
        if(ranks.contains(15) || ranks.contains(16) || ranks.contains(17)) return false;;//不包含2和大小王
        int i = 0 ;
        for(i = 1; i < ranks.size(); i ++){
            if (ranks.get(i) - ranks.get(i - 1) != 1) return false;//是否相邻
        }
        return new HashSet<>(ranks).size() == ranks.size(); // 不能有重复
    }

    private static boolean isDoubleSequence(List<PokerCard> cards){
        if (cards.size() % 2 != 0) return false;//是不是偶数张

        Map<Integer, Long> map = countRanks(cards);// 统计出现次数
        //遍历map
        //只要某个点数出现次数 == 2，就把该点数加入 pairs
        List<Integer> pairs = new ArrayList<>();
        for (Map.Entry<Integer, Long> entry : map.entrySet()) {
            if (entry.getValue() == 2) pairs.add(entry.getKey());
        }
        //对子数量要大于三
        if (pairs.size() < 3) return false;
        //排序查看是否连续
        Collections.sort(pairs);
        for (int i = 1; i < pairs.size(); i++) {
            if (pairs.get(i) - pairs.get(i - 1) != 1) return false;
        }
        return true;
    }
    private static boolean isTripleSequence(List<PokerCard> cards){
        if(cards.size() % 3 != 0) return false;

        Map<Integer, Long> map = countRanks(cards);
        List<Integer> triples = new ArrayList<>();
        for (Map.Entry<Integer, Long> entry : map.entrySet()) {
            if (entry.getValue() == 3) triples.add(entry.getKey());
        }

        if (triples.size() < 2) return false;
        Collections.sort(triples);
        for (int i = 1; i < triples.size(); i++) {
            if (triples.get(i) - triples.get(i - 1) != 1) return false;
        }
        return true;
    }


    private static Map<Integer, Long> countRanks(List<PokerCard> cards) {
        return cards.stream() // 把牌变成流
                .collect(Collectors.groupingBy( // 收集器：分组
                        PokerCard::getRank, // 以点数当 key
                        Collectors.counting()));  // value 是该点数出现次数
    }

    private static List<Integer> getSortedRanks(List<PokerCard> cards) {
        return cards.stream()   // 把牌变成流
                .map(PokerCard::getRank) // 取点数
                .distinct()
                .sorted() // 去重并升序
                .toList();
    }

    // 比较两组牌（前提：同一牌型）
    public static boolean canBeat(List<PokerCard> last, List<PokerCard> current) {
        CardType type1 = evaluate(last);
        CardType type2 = evaluate(current);

        if(type1 == CardType.INVALID || type2 == CardType.INVALID) return false;
        // 王炸最大
        if (type2 == CardType.JOKER_BOMB) return true;
        if (type1 == CardType.JOKER_BOMB) return false;

        // 炸弹比任何非炸弹大
        if (type2 == CardType.BOMB && type1 != CardType.BOMB) return true;
        if (type1 == CardType.BOMB && type2 != CardType.BOMB) return false;

        // 其他牌型必须相同才能比较
        if (type1 != type2 || last.size() != current.size()) return false;

        // 比较牌型的主值大小
        int rank1 = getMainRank(last, type1);
        int rank2 = getMainRank(current, type2);
        return rank2 > rank1;
    }

    private static int getMainRank(List<PokerCard> cards, CardType type) {
        Map<Integer, Long> rankCounts = countRanks(cards);

        switch (type) {
            case SINGLE:
            case PAIR:
            case STRAIGHT:
            case DOUBLE_SEQUENCE:
            case JOKER_BOMB:
                // 最后一张牌点数最大（已排序）
                return cards.get(cards.size() - 1).getRank();

            case TRIPLE_WITH_SINGLE:
            case TRIPLE_WITH_PAIR:
            case TRIPLE_SEQUENCE:
                // 找出出现次数为3的牌的点数中最大的
                return rankCounts.entrySet().stream()
                        .filter(entry -> entry.getValue() == 3) // 只要“出现 3 次”的条目
                        .map(Map.Entry::getKey) // 取出它们的点数 key
                        .max(Integer::compareTo)// 在 key 里找最大值
                        .orElse(0);// 如果找不到（理论上不会），给 0

            case BOMB:
                // 炸弹：四张一样的牌，随便拿一个
                return rankCounts.entrySet().stream()
                        .filter(entry -> entry.getValue() == 4)//只要“出现 4 次”的条目
                        .map(Map.Entry::getKey)//取出点数
                        .findFirst()//拿第一条
                        .orElse(0);

            default:
                return 0;
        }
    }

}
