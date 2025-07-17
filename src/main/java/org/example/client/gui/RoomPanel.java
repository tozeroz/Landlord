package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.common.constant.ColorType;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.model.GameMessage;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoomPanel extends BackgroundPanel{
    private JLabel roomIdLabel; // 显示房间号的标签
    private JLabel playerCountLabel; // 显示当前人数的标签
    private JButton startButton;
    private JButton exitButton;

    private DefaultListModel<String> playerListModel; // 用于显示玩家名字的列表模型
    private JList<String> playerList;                 // 显示玩家名字的列表组件

    private String roomId;
    private List<String> players = new ArrayList<>();

    private final GameClientFrame frame;

    public RoomPanel(GameClientFrame frame, String roomId){
        super("/images/background4.png");
        this.frame = frame;
        this.roomId = roomId;
        iniComponents();
        playerListModel = new DefaultListModel<>();
        JList<String> playerList = new JList<>(playerListModel);
    }

    private void iniComponents(){
        setLayout(null);

        //房间号显示
        roomIdLabel = new JLabel("房间号： " + roomId);
        roomIdLabel.setBackground(ColorType.word3);
        roomIdLabel.setFont(new Font("微软雅黑", Font.BOLD, 26));
        roomIdLabel.setBounds(350, 50, 300, 40);
        add(roomIdLabel);

        //玩家数量显示
        playerCountLabel = new JLabel(":当前人数： 1 / 3");
        playerCountLabel.setFont(new Font("微软雅黑", Font.BOLD, 26));
        playerCountLabel.setBounds(320, 480, 300, 40);
        add(playerCountLabel);

        // 开始游戏按钮（房主专属）
        startButton = new RoundedButton("开始游戏",15, 150, 50, ColorType.button1);
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 24));
        startButton.setBounds(630, 470, 180, 50);
        //startButton.setEnabled(false); // 默认不可点击
        //startButton.addActionListener(e -> handleStartGame());
        add(startButton);

        // 退出房间按钮
        exitButton = new RoundedButton("退出房间", 15, 150, 50, ColorType.button1);
        exitButton.setFont(new Font("微软雅黑", Font.BOLD, 24));
        exitButton.setBounds(10, 10, 180, 50);
        exitButton.addActionListener(e -> handleExitRoom());
        add(exitButton);

        //开始游戏
        startButton.addActionListener(e -> {
            GameMessage msg = new GameMessage(MessageType.START_GAME_CHOSE);
            msg.put(KeyType.USERNAME, GameClientFrame.getInstance().getCurrentUser().getUsername());
            msg.put(KeyType.ROOM_ID, roomId);
            //System.out.println("调试开始游戏按钮：" + msg.getString(KeyType.USERNAME));
            SocketClient.sendMessage(msg);
        });
    }

    /**
     * 更新玩家列表，参数是从服务器返回的 List<Map<String,Object>>
     */
    public void updatePlayerList(List<Map<String, Object>> players) {
        playerListModel.clear();
        if (players == null) return;

        for (Map<String, Object> playerMap : players) {
            // 取出玩家名字
            Object usernameObj = playerMap.get("username");
            String username = usernameObj != null ? usernameObj.toString() : "未知玩家";

            playerListModel.addElement(username);
        }

        // 更新人数显示
        playerCountLabel.setText("当前人数：" + playerListModel.size());
    }

    private boolean isCurrentUserHost() {
        return players.size() > 0 &&
                players.get(0).equals(frame.getCurrentUser().getUsername());
    }

    private void handleExitRoom() {
        GameMessage msg = new GameMessage(MessageType.EXIT_ROOM);
        msg.put(KeyType.ROOM_ID, roomId);
        msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());

        SocketClient.sendMessage(msg);
        frame.showPage(PageConstants.LOBBY);
    }
}
