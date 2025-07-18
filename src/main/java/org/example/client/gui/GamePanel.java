package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.common.constant.CardType;
import org.example.common.constant.ColorType;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.model.GameMessage;
import org.example.common.model.PokerCard;
import org.example.common.model.CardTypeEvaluator;
import org.example.server.controller.PlayController;

import javax.smartcardio.Card;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.*;
import java.util.List;

import static org.example.client.util.MusicManager.playButtonSound;

public class GamePanel extends BackgroundPanel{
    private final GameClientFrame frame;

    private JLabel roomIdLabel; // 显示房间号的标签
    private JLabel statusLabel;//游戏提示消息
    private JButton playButton;//出牌按钮
    private JButton passButton;// 不出按钮
    private JButton grabButton;//抢地主按钮
    private JButton passGrabButton;//不抢地主按钮

    private JPanel selfPanel;//自己
    private JPanel leftPanel;//上家
    private JPanel rightPanel;//下家

    private final List<Map<String, Object>> players;
    private final List<String> playerNames;
    private final String roomId;

    private JPanel handPanel;//玩家头像面板
    private JPanel bottomCardPanel; // 底牌面板
    private JLabel landlordLabel;
    private List<PokerCard> handCards = new ArrayList<>();//玩家手牌
    private final Set<JLabel> selectedCards = new HashSet<>();//记录已选中的卡牌
    private final Map<String, Integer> playerCardCount = new HashMap<>();//跟踪每位玩家的牌数
    // 添加剩余牌数标签的映射
    private final Map<String, JLabel> playerCountLabels = new HashMap<>();

    private JPanel centerPlayArea;//出牌面板
    private JLabel[] remainingCardsLabels = new JLabel[3]; // 三个玩家的剩余牌数

    private PlayController playController;

    private List<PokerCard> lastPlayedCards = new ArrayList<>();    //上一个玩家出的牌
    private String lastPlayerName;//上一个玩家名
    private boolean isNewRound = true;//是否新一轮


    public GamePanel(GameClientFrame frame, List<Map<String, Object>> players, List<String> playerNames,String roomId){
        super("/images/background5.1.png");
        this.frame = frame;
        this.players = players;
        this.playerNames = playerNames;
        this.roomId = roomId;

        initComponents();

        renderPlayers();

        this.playController = new PlayController(this);
    }

    private void initComponents(){
        setLayout(null);

        // 房间号
        roomIdLabel = new JLabel("房间号：" + roomId);
        roomIdLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        roomIdLabel.setForeground(Color.WHITE);
        roomIdLabel.setBounds(10, 5, 180, 30);
        add(roomIdLabel);

        // 状态提示
        statusLabel = new JLabel("等待玩家出牌...");
        statusLabel.setBackground(Color.WHITE);
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        statusLabel.setForeground(Color.YELLOW);
        statusLabel.setBounds(315, 200, 280, 30);
        add(statusLabel);

        // 显示底牌区域（放顶部中间）
        bottomCardPanel = new JPanel(null);
        bottomCardPanel.setOpaque(false);
        bottomCardPanel.setBounds(180,350 , 300, 100);
        add(bottomCardPanel);

        // 显示地主名
        landlordLabel = new JLabel("");
        landlordLabel.setForeground(Color.RED);
        landlordLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        landlordLabel.setBounds(600, 5, 300, 30); // 左上角
        add(landlordLabel);

        // 手牌区域面板
        handPanel = new JPanel();
        handPanel.setLayout(null);
        //handPanel.setBackground(Color.WHITE);
        handPanel.setOpaque(false); // 透明背景
        handPanel.setBounds(80, 310, 700, 140); // 底部中间
        add(handPanel);

        //初始化出牌区域
        centerPlayArea = new JPanel();
        centerPlayArea.setOpaque(false);
        centerPlayArea.setBounds(320, 120, 600, 100); // 根据背景调整位置
        centerPlayArea.setLayout(null);
        add(centerPlayArea);

        //底牌面板
        bottomCardPanel = new JPanel();
        bottomCardPanel.setOpaque(false);
        bottomCardPanel.setBounds(270, 0, 300, 140); // 中间位置
        add(bottomCardPanel);

        // 出牌按钮
        playButton = new RoundedButton("出牌", 15, ColorType.button2);
        playButton.setBounds(295, 280, 80, 40);
        playButton.setVisible(false); // 初始隐藏
        add(playButton);

        // 不出按钮
        passButton = new RoundedButton("不出", 15, ColorType.button1);
        passButton.setBounds(415, 280, 80, 40);
        passButton.setVisible(false);
        add(passButton);

        // 抢地主按钮
        grabButton = new RoundedButton("抢地主", 15, ColorType.button2);
        grabButton.setBounds(295, 280, 80, 40);
        grabButton.setVisible(false);
        add(grabButton);

        // 不抢按钮
        passGrabButton = new RoundedButton("不抢", 15, ColorType.button1);
        passGrabButton.setBounds(415, 280, 80, 40);
        passGrabButton.setVisible(false);
        add(passGrabButton);

        // 添加按钮事件
        grabButton.addActionListener(e -> {
            playButtonSound();
            sendLandlordChoice(true);
        });
        passGrabButton.addActionListener(e -> {
            playButtonSound();
            sendLandlordChoice(false);
        });
        playButton.addActionListener(e-> {
            playButtonSound();
            sendCardsChoice(true);
        });
        passButton.addActionListener(e -> {
            playButtonSound();
            sendCardsChoice(false);
        });

        // 三个头像面板（背景透明）
        selfPanel = new JPanel(null);
       // selfPanel.setBackground(Color.WHITE);
        selfPanel.setOpaque(false);
        selfPanel.setBounds(240, 450, 160, 90);  // 自己放下方中间
        add(selfPanel);

        leftPanel = new JPanel(null);
       // leftPanel.setBackground(Color.WHITE);
        leftPanel.setOpaque(false);
        leftPanel.setBounds(30, 200, 160, 85);   // 上家放左侧中间
        add(leftPanel);

        rightPanel = new JPanel(null);
        //rightPanel.setBackground(Color.WHITE);
        rightPanel.setOpaque(false);
        rightPanel.setBounds(700, 200, 160, 85); // 下家放右侧中间
        add(rightPanel);
    }

    // 头像面板：添加角色图片、用户名、余额
    private JLabel addPlayerAvatar(JPanel panel, String username, String role, int money, int count) {
        panel.removeAll();

        // 角色头像
        String imagePath = "/profile/" + role + ".jpg";
        ImageIcon originalIcon = new ImageIcon(getClass().getResource(imagePath));

        // 计算缩放比例（目标大小100x100）
        int targetWidth = 70;
        int targetHeight = 70;
        Image scaledImage = originalIcon.getImage().getScaledInstance(
                targetWidth,
                targetHeight,
                Image.SCALE_SMOOTH
        );

        JLabel avatar = new JLabel(new ImageIcon(scaledImage));
        avatar.setBounds(0, 0, 70, 70);
        panel.add(avatar);

        // 昵称
        JLabel nameLabel = new JLabel(username);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        nameLabel.setBounds(80, 2, 100, 30);
        panel.add(nameLabel);

        // 金币
        JLabel moneyLabel = new JLabel("金币： " + money);
        moneyLabel.setForeground(Color.YELLOW);
        moneyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        moneyLabel.setBounds(80, 19, 100, 30);
        panel.add(moneyLabel);

        // 剩余牌数标签 - 使用JLabel并返回引用
        JLabel countLabel = new JLabel("剩余牌数: " + count);
        countLabel.setForeground(Color.YELLOW);
        countLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        countLabel.setBounds(80, 36, 100, 30); // 调整位置在金币下方
        panel.add(countLabel);

        panel.revalidate();
        panel.repaint();

        return countLabel; // 返回标签引用
    }

    //返回当前玩家
    private String getSelfName(){
        return playerNames.get(0);
    }

    //发送出牌消息（绑定按钮
    private void sendCardsChoice(boolean isPlay) {
        if (isPlay) {
            //选择的牌
            List<PokerCard> selected = getSelectedCards(); // 使用已实现的方法

            //判断是否能出牌，ui先不刷新，只初步判断是否合法
            System.out.println("用户尝试出牌：" + frame.getCurrentUser().getUsername() + selected);
            if(playController.tryPlayCards(getSelfName(), selected)){
                // 发送出牌消息
                GameMessage msg = new GameMessage(MessageType.PLAY_CARDS);
                msg.put(KeyType.ROOM_ID, roomId);
                msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
                msg.put(KeyType.SELECTED_CARD, selected);
                SocketClient.sendMessage(msg);

                // 更新状态
                lastPlayedCards = selected;
                isNewRound = false;
            }
        } else {
            // 发送不出消息
            GameMessage msg = new GameMessage(MessageType.PASS);
            msg.put(KeyType.ROOM_ID, roomId);
            msg.put(KeyType.LAST_CARDS, lastPlayedCards);//上一个玩家出的牌
            msg.put(KeyType.LAST_USER, lastPlayerName);//上一个玩家名
            msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
            SocketClient.sendMessage(msg);

            // 本地状态更新
            isNewRound = false; // 等待服务器确认是否进入新回合
            showPlayButtons(false); // 隐藏按钮
        }
    }

    // 查找指定用户名的玩家信息
    private Map<String, Object> findPlayerInfoByName(String name) {
        for (Map<String, Object> map : players) {
            if (name.equals(map.get(KeyType.USERNAME))) {
                return map;
            }
        }
        return null;
    }

    // 更新地主状态
    public void updateLandlordStatus(String playerName) {
        if (playerName.equals(frame.getCurrentUser().getUsername())) {
            statusLabel.setText("请决定是否抢地主");
        } else {
            statusLabel.setText("等待 " + playerName + " 决定是否抢地主");
        }
    }
    public void setStatusLabel(String status) {
        statusLabel.setText(status);
    }

    // 显示/隐藏抢地主按钮
    public void showLandlordButtons(boolean show) {
        grabButton.setVisible(show);
        passGrabButton.setVisible(show);
    }

    public void showPlayButtons(boolean show) {
        playButton.setVisible(show);
        passButton.setVisible(show);
    }
    // 发送抢地主选择
    private void sendLandlordChoice(boolean grab) {
        GameMessage msg = new GameMessage(MessageType.CHOOSE_LANDLORD);
        msg.put("room_id", roomId);
        msg.put("username", frame.getCurrentUser().getUsername());
        msg.put("grab", grab);

        SocketClient.sendMessage(msg);
        showLandlordButtons(false); // 隐藏按钮
    }

    //添加底牌panel
    public void addBottomCards(List<PokerCard> bottomCards){
        // 添加底牌到手牌
        handCards.addAll(bottomCards);
        String selfName = frame.getCurrentUser().getUsername();
        renderHandCards();

        // 更新牌数
        int newCount = playerCardCount.getOrDefault(selfName, 0) + bottomCards.size();
        updatePlayerCardCount(selfName, newCount);
    }
    public void removeSelectedCards(List<PokerCard> selectedCards, String username) {
        handCards.removeAll(selectedCards);
        System.out.println(username +": removeSelectedCards: " + selectedCards + " removecards数量：" + selectedCards.size());
        System.out.println("remove之后手牌：" + handCards + " handCards数量: " + handCards.size());
//        // 更新牌数
//        int newCount = playerCardCount.getOrDefault(username, 0) - selectedCards.size();
//        updatePlayerCardCount(username, newCount);

        renderHandCards();
    }

    public void showLandlord(String name) {
        landlordLabel.setText("地主：" + name);
    }

    public void showBottomCards(List<PokerCard> cards) {
        bottomCardPanel.removeAll();
        int cardWidth = 60;
        int overlap = 20;

        for (int i = 0; i < cards.size(); i++) {
            PokerCard card = cards.get(i);
            ImageIcon icon = new ImageIcon(getClass().getResource(card.getImagePath()));
            Image scaled = icon.getImage().getScaledInstance(60, 80, Image.SCALE_SMOOTH);
            JLabel label = new JLabel(new ImageIcon(scaled));
            label.setBounds(i * (cardWidth - overlap), 0, cardWidth, 80);
            bottomCardPanel.add(label);
        }

        bottomCardPanel.revalidate();
        bottomCardPanel.repaint();
    }

    // 添加出牌显示方法
    public void showPlayedCards(String player, List<PokerCard> cards) {
        centerPlayArea.removeAll();
        int cardWidth = 60;
        int overlap = 20;

        for (int i = cards.size() - 1; i >= 0; i--) {
            PokerCard card = cards.get(i);
            ImageIcon icon = new ImageIcon(getClass().getResource(card.getImagePath()));
            Image scaled = icon.getImage().getScaledInstance(cardWidth, 80, Image.SCALE_SMOOTH);
            JLabel label = new JLabel(new ImageIcon(scaled));
            label.setBounds(i * (cardWidth - overlap), 0, cardWidth, 80);
            centerPlayArea.add(label);
        }
        centerPlayArea.revalidate();
        centerPlayArea.repaint();
    }

    //设置当前用户的手牌
    public void setHandCards(List<PokerCard> handCards) {
        this.handCards = handCards;
        renderHandCards();
        //初始化手牌数量
        String selfName = frame.getCurrentUser().getUsername();
        playerCardCount.put(selfName, handCards.size()); // 初始化自己手牌数量
    }

    //渲染手牌
    private void renderHandCards(){
        System.out.println("Rendering hand cards. Count: " + handCards.size());
        //清空原有手牌
        handPanel.removeAll();

        //按点数排序手牌
        Collections.sort(handCards, (c1, c2) ->{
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

        int cardWidth = 70; // 牌宽度（显示部分）
        int cardHeight = 89; // 牌高度
        int overlap = 40;   // 重叠部分
        int totalWidth = cardWidth + (handCards.size() - 1) * (cardWidth - overlap);
        int startX = (handPanel.getWidth() - totalWidth) / 2; // 居中布局

        // 基础Y坐标 - 初始位置在面板中间
        int baseY = 25; // 留出顶部100像素空间
        for(int i = handCards.size() - 1; i >= 0; i--){
            PokerCard card = handCards.get(i);

            System.out.println("Card #" + i + ": " + card.getSuit() + " " + card.getRank() +
                    ", Path: " + card.getImagePath());

            // 安全加载图片
            ImageIcon originalIcon = null;
            try {
                URL imageUrl = getClass().getResource(card.getImagePath());
                if (imageUrl == null) {
                    System.err.println("Image not found: " + card.getImagePath());
                    // 使用默认错误图片
                    originalIcon = new ImageIcon(getClass().getResource("/poker/error.png"));
                } else {
                    originalIcon = new ImageIcon(imageUrl);
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + card.getImagePath());
                e.printStackTrace();
                originalIcon = new ImageIcon(getClass().getResource("/poker/error.png"));
            }

            // 缩放图片（保持宽高比）
            int scaledWidth = cardWidth;
            int scaledHeight = cardHeight;

            if (originalIcon != null) {
                // 如果原始图片比例不同，调整缩放尺寸
                double aspectRatio = (double) originalIcon.getIconWidth() / originalIcon.getIconHeight();
                if (aspectRatio > (double) cardWidth / cardHeight) {
                    scaledHeight = (int) (scaledWidth / aspectRatio);
                } else {
                    scaledWidth = (int) (scaledHeight * aspectRatio);
                }

                Image scaledImage = originalIcon.getImage().getScaledInstance(
                        scaledWidth,
                        scaledHeight,
                        Image.SCALE_SMOOTH
                );

                JLabel cardLabel = new JLabel(new ImageIcon(scaledImage));
                cardLabel.setName(card.toString()); // 设置标识

                int x = startX + i * (cardWidth - overlap);
                int y = baseY; // 初始 Y 坐标
                cardLabel.setBounds(x, y, scaledWidth, scaledHeight);

                // 添加点击事件 - 选中卡牌向上偏移
                cardLabel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (selectedCards.contains(cardLabel)) {
                            // 已选中 -> 取消选中
                            cardLabel.setLocation(cardLabel.getX(), baseY);
                            selectedCards.remove(cardLabel);
                        } else {
                            // 未选中 -> 选中向上移动
                            cardLabel.setLocation(cardLabel.getX(), cardLabel.getY() - 20);
                            selectedCards.add(cardLabel);
                        }
                    }
                });

                handPanel.add(cardLabel);
            } else {
                System.err.println("Skipping card due to null icon");
            }
        }

        handPanel.revalidate();
        handPanel.repaint();
    }

    //获取所有被选中的牌（用来出牌）
    public List<PokerCard> getSelectedCards() {
        List<PokerCard> selected = new ArrayList<>();
        for (JLabel label : selectedCards) {
            String name = label.getName(); // 格式如 Spade14
            for (PokerCard card : handCards) {
                if (card.toString().equals(name)) {
                    selected.add(card);
                    break;
                }
            }
        }
        return selected;
    }

    // 辅助方法：获取元素在数组中的索引
    private int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return -1;
    }

    // 渲染三位玩家的信息
    private void renderPlayers() {

        for (int i = 0; i < playerNames.size(); i++) {
            String name = playerNames.get(i);
            Map<String, Object> info = findPlayerInfoByName(name);
            if (info == null) continue;

            String role = (String) info.get(KeyType.ROLENAME);
            try {
                int money = ((Number) info.get(KeyType.MONEY)).intValue();
                int count = ((Number) info.get(KeyType.HAND_COUNT)).intValue();


            playerCardCount.put(name, count); // 记录每个人的初始牌数

            JPanel panel = (i == 0) ? selfPanel : (i == 1 ? rightPanel : leftPanel);

            // 添加玩家头像和牌数标签
            JLabel countLabel = addPlayerAvatar(panel, name, role, money, count);

            // 保存牌数标签的引用
            playerCountLabels.put(name, countLabel);
                } catch (ClassCastException e) {
                    System.err.println("字段类型错误 -> " + info);
                    throw e;
            }
        }
    }

    //找某位玩家的手牌数量
    public int findPlayerHandCount(String name) {
        return playerCardCount.getOrDefault(name, 0);
    }


//    //出牌
//    public void playCards(String player, List<Card> cards) {
//        if (player.equals(playerNames.get(0))) {
//            handCards.removeAll(cards);
//            renderHandCards(); // 重新渲染手牌
//        }
//
//        // 更新牌数
//        int newCount = playerCardCount.getOrDefault(player, 0) - cards.size();
//        updatePlayerCardCount(player, newCount);
//
//        centerPlayArea.showCards(player, cards); // 显示到桌面中央区域
//        updateCardCountDisplay();// 刷新头像区显示
//    }


    public void setNewRound(boolean b) {
        this.isNewRound = b;
    }

    // 更新指定玩家的剩余牌数
    public void updatePlayerCardCount(String playerName, int count) {
        playerCardCount.put(playerName, count);

        // 更新头像面板上的标签
        if (playerCountLabels.containsKey(playerName)) {
            playerCountLabels.get(playerName).setText("剩余牌数: " + count);
        }

    }

    public void updateLastPlayedCards(List<PokerCard> cards, String player, boolean isNewRound) {
        System.out.println("上一轮：用户：" + player + "出的牌：" + cards.toString() + "isNewRound" + isNewRound);
        this.lastPlayedCards = cards;
        this.lastPlayerName = player;
        this.isNewRound = isNewRound;
    }

    public List<PokerCard>  getLastPlayedCards() {
        return lastPlayedCards;
    }
    public void setLastPlayedCards(List<PokerCard> lastPlayedCards) {
        this.lastPlayedCards = lastPlayedCards;
    }
    public String getLastPlayerName(){
        return lastPlayerName;
    }
    public void setLastPlayerName(String playerName){
        this.lastPlayerName = playerName;
    }

    public boolean isNewRound() {
        return isNewRound;
    }


    public void clearLastPlayedCards() {
        centerPlayArea.removeAll();
        centerPlayArea.revalidate();
        centerPlayArea.repaint();

        lastPlayedCards = new ArrayList<>();
        lastPlayerName = null;
    }

}



