package org.example.client.gui;

import org.example.client.manager.UIManager;
import org.example.client.net.SocketClient;
import org.example.common.constant.ColorType;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.model.GameMessage;
import org.example.common.model.User;

import javax.swing.*;
import java.awt.*;

import static org.example.client.util.MusicManager.playButtonSound;

public class LobbyPanel extends BackgroundPanel{
    private final GameClientFrame frame;
    JLabel moneyLabel = null;
    public LobbyPanel(GameClientFrame frame){
        super("/images/background3.jpg");
        this.frame = frame;
        setLayout(new  BorderLayout());

        JPanel root = rootPanel();
        add(root);
    }

    //基础布局
    private JPanel rootPanel(){
        JPanel rootPanel = new JPanel();
        rootPanel.setLayout(new BoxLayout(rootPanel, BoxLayout.Y_AXIS));
        rootPanel.setOpaque(false); // 透明，显示背景图
        //上
        JPanel topPanel = new JPanel();
        topPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        topPanel.setBackground(new Color(239, 82, 138, 0));
        topPanel.setPreferredSize(new Dimension(0, 60));
        rootPanel.add(topPanel);

        topPanel.setLayout(new BorderLayout());
        JPanel labelpanel = labelGroupPanel();
        topPanel.add(labelpanel, BorderLayout.CENTER);

        //中
        JPanel centerPanel = new JPanel();
        centerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        centerPanel.setPreferredSize(new Dimension(0, 350)); // 控制中部高度
        centerPanel.setBackground(new Color(136, 222, 249, 0));
        rootPanel.add(centerPanel);
        //下
        JPanel bottomPanel = new JPanel();
        bottomPanel.setPreferredSize(new Dimension(0, 300)); // 底部高度
        bottomPanel.setBackground(new Color(147, 130, 253, 0));


        bottomPanel.setLayout(new BorderLayout());

        JPanel wrapper1 = new JPanel();
        wrapper1.setOpaque(false);
        wrapper1.setLayout(new FlowLayout(FlowLayout.LEFT, 25, 30));
        wrapper1.setBackground(new Color(239, 82, 138, 0));
        wrapper1.add(buttonGroupPanel());

        JPanel wrapper2 = new JPanel();
        wrapper2.setOpaque(false);
        wrapper2.setLayout(new FlowLayout(FlowLayout.RIGHT, 25, 30));
        wrapper2.setBackground(new Color(239, 82, 138, 0));
        wrapper2.add(buttonGroupPanel1());

        bottomPanel.add(wrapper2, BorderLayout.EAST);
        bottomPanel.add(wrapper1, BorderLayout.WEST); // 靠左放按钮组

        rootPanel.add(bottomPanel);
        return rootPanel;
    }
    //按钮组件
    private JPanel buttonGroupPanel(){
        JPanel buttonGroupPanel = new JPanel();
        buttonGroupPanel.setOpaque(false); // 设置透明
        buttonGroupPanel.setLayout(new BoxLayout(buttonGroupPanel, BoxLayout.Y_AXIS)); // 垂直排列
        //buttonGroupPanel.setBounds(10, 300, 200, 500); // 设置位置和大小
       // buttonGroupPanel.setSize(200, 250);

        RoundedButton createRoomBtn = new RoundedButton("创建房间", 25, 150, 80,new Color(239, 82, 138, 185));
        RoundedButton joinRoomBtn = new RoundedButton("加入房间", 25, 150, 80,new Color(0, 186, 244, 185 ));

        createRoomBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinRoomBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        buttonGroupPanel.add(Box.createVerticalStrut(10));
        buttonGroupPanel.add(createRoomBtn);
        buttonGroupPanel.add(Box.createVerticalStrut(25));
        buttonGroupPanel.add(joinRoomBtn);
        buttonGroupPanel.add(Box.createVerticalGlue());

        //创建房间按钮监听器
        createRoomBtn.addActionListener(e->{
            playButtonSound();
            GameMessage msg = new GameMessage(MessageType.CREAT_ROOM);
            msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());

            SocketClient.sendMessage(msg);

        });

        joinRoomBtn.addActionListener(e ->{
            playButtonSound();
            String roomId = InputDialog.showInputDialog(frame, "请输入房间号：", "加入房间");
            if(roomId != null && !roomId.trim().isEmpty()){
                GameMessage msg = new GameMessage(MessageType.JOIN_ROOM);
                msg.put(KeyType.ROOM_ID, roomId.trim());
                msg.put(KeyType.USERNAME, GameClientFrame.getInstance().getCurrentUser().getUsername());
                SocketClient.sendMessage(msg); // 发送加入房间请求
            }
        });
        return buttonGroupPanel;
    }

    //按钮组件
    private JPanel buttonGroupPanel1(){
        JPanel buttonGroupPanel1 = new JPanel();
        buttonGroupPanel1.setOpaque(false); // 设置透明
        buttonGroupPanel1.setLayout(new BoxLayout(buttonGroupPanel1, BoxLayout.Y_AXIS)); // 垂直排列
        //buttonGroupPanel.setBounds(10, 300, 200, 500); // 设置位置和大小
        // buttonGroupPanel.setSize(200, 250);

        RoundedButton characterBtn = new RoundedButton("角色", 20, 120, 40,new Color(80, 30, 185, 180));
        RoundedButton rankingBtn = new RoundedButton("排行榜", 20, 120, 40,new Color(80, 30, 185, 180 ));
        RoundedButton friendsBtn = new RoundedButton("好友", 20, 120, 40, new Color(80, 30, 185, 180 ));
        RoundedButton backBtn = new RoundedButton("退出", 20, 120, 40, new Color(80, 30, 185, 180));
        // 设置间距
        characterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        rankingBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        friendsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        backBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonGroupPanel1.add(characterBtn);
        buttonGroupPanel1.add(Box.createRigidArea(new Dimension(0, 20))); // 垂直间隔
        buttonGroupPanel1.add(friendsBtn);
        buttonGroupPanel1.add(Box.createRigidArea(new Dimension(0, 20))); // 垂直间隔
        buttonGroupPanel1.add(rankingBtn);
        buttonGroupPanel1.add(Box.createRigidArea(new Dimension(0, 20)));
        buttonGroupPanel1.add(backBtn);

        //退出按钮绑定
        backBtn.addActionListener(e->{
            playButtonSound();
            GameMessage msg = new GameMessage(MessageType.BACKUP);
            msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());

            SocketClient.sendMessage(msg);
        });

        //角色按钮绑定
        characterBtn.addActionListener(e->{
            playButtonSound();
            SelectRolePanel selectRolePanel = new SelectRolePanel(frame);
            GameClientFrame.getInstance().addPage(PageConstants.SELECT_ROLE, selectRolePanel );
            UIManager.getInstance().showPage(PageConstants.SELECT_ROLE);
        });

        rankingBtn.addActionListener(e -> {
            playButtonSound();
            RankingPanel rankingPanel = new RankingPanel(frame); // 创建排行榜页面
            GameClientFrame.getInstance().addPage(PageConstants.RANKING, rankingPanel);
            UIManager.getInstance().showPage(PageConstants.RANKING);

            // 向服务端请求排行榜数据
            GameMessage msg = new GameMessage(MessageType.REQUEST_RANKING);
            msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
            SocketClient.sendMessage(msg);
        });

        return buttonGroupPanel1;
    }

    private JPanel labelGroupPanel(){
        JPanel labelGroupPanel = new JPanel();
        labelGroupPanel.setOpaque(false);
        labelGroupPanel.setLayout(new BoxLayout(labelGroupPanel, BoxLayout.X_AXIS));

        // 设置字体和颜色
        Font font = new Font("微软雅黑", Font.BOLD, 16); // 字体：Arial，加粗，大小16
        Color textColor = ColorType.word1;

        User user = null;
        if (frame != null) {
            user = frame.getCurrentUser();
            System.out.println(frame);
//            System.out.println(user.toString());
        }

        JLabel usernameLabel = new JLabel("用户名: " + (user != null ? user.getUsername() : "未知"));
        JLabel useridLabel = new JLabel("ID: " + (user != null ? user.getUserId() : "未知"));
        moneyLabel = new JLabel("金币: " + (user != null ? user.getMoney() : 0));
        JLabel totalScoreLabel = new JLabel("总分: " + (user != null ? user.getTotalScore() : 0));

        // 设置字体和颜色
        usernameLabel.setFont(font);
        usernameLabel.setForeground(textColor);
        useridLabel.setFont(font);
        moneyLabel.setFont(font);
        totalScoreLabel.setFont(font);
        useridLabel.setForeground(textColor);
        moneyLabel.setForeground(textColor);
        totalScoreLabel.setForeground(textColor);

        labelGroupPanel.add(Box.createHorizontalStrut(20));//分隔按钮
        labelGroupPanel.add(usernameLabel);
        labelGroupPanel.add(Box.createHorizontalStrut(20));
        labelGroupPanel.add(useridLabel);
        labelGroupPanel.add(Box.createHorizontalGlue());
        labelGroupPanel.add(moneyLabel);
        labelGroupPanel.add(Box.createHorizontalStrut(20));
        labelGroupPanel.add(totalScoreLabel);
        labelGroupPanel.add(Box.createHorizontalStrut(20));

        labelGroupPanel.setOpaque(true);
        labelGroupPanel.setBackground(ColorType.bk1);
        return labelGroupPanel;
    }

    public void refreshMoneyDisplay() {
        // 获取当前用户
        User currentUser = GameClientFrame.getInstance().getCurrentUser();

        // 假设你有一个显示金币的JLabel
        moneyLabel.setText("金币: " + currentUser.getMoney());

    }
}
