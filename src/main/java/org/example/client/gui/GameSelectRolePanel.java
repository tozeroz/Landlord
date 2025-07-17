package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.client.role.RoleInfo;
import org.example.client.role.RoleState;
import org.example.common.constant.ColorType;
import org.example.common.model.GameMessage;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.constant.KeyType;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;


public class GameSelectRolePanel extends SelectRolePanel{
    private ReadyToggleButton readyButton;
    private final GameClientFrame frame;

    public GameSelectRolePanel(GameClientFrame frame, String roomId) {
        super(frame);
        this.frame = frame;
        initReadyButton(roomId);
    }

    private void initReadyButton(String roomId) {
        readyButton = new ReadyToggleButton(roomId);
        readyButton.setFont(new Font("微软雅黑", Font.BOLD, 22));
        readyButton.setBounds(750, 20, 120, 40); // 放在右上角
        readyButton.setOpaque(true); // 让它绘制背景
        readyButton.setContentAreaFilled(true); // 填充背景
        readyButton.setBorderPainted(false);
        readyButton.setBackground(ColorType.button1);
        readyButton.setForeground(Color.WHITE);

        // 添加到父类 topPanel 的右边
        JPanel top = getTopPanel();
        top.add(Box.createHorizontalStrut(20)); // 间距
        top.add(readyButton);
        top.revalidate(); // 刷新布局
        top.repaint();

        //更改退出为不可选中
        getExitBtn().setEnabled(false);
    }
    private class ReadyToggleButton extends RoundedButton {
        private final String roomId;
        private boolean prepared = false;          // 当前是否已准备

        public ReadyToggleButton(String roomId) {
            super("准备游戏", 15, 150, 50, ColorType.button1);
            this.roomId = roomId;
            setFont(new Font("微软雅黑", Font.BOLD, 24));
            setForeground(Color.WHITE);
            setFocusPainted(false);

            addActionListener(e -> toggleReady());
        }

        private void toggleReady() {
            System.out.println(frame.getCurrentUser() + "\n当前选择的是：" + frame.getSelectedRoleName());
            // 必须选择了角色才能准备
            if (frame.getSelectedRoleName() == null || frame.getSelectedRoleName().isEmpty() || frame.getSelectedRoleName().equals("unselected")) {
                TipDialog.showMessage(frame, "请先选择一个角色！");
                return;
            }

            prepared = !prepared;                  // 切换状态
            setText(prepared ? "取消准备" : "准备游戏");
            repaint();                             // 立即重绘（颜色变化）

            // 向服务器发消息
            GameMessage msg = new GameMessage(
                    prepared ? MessageType.READY_GAME : MessageType.CANCEL_READY);
            msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
            msg.put(KeyType.ROOM_ID, roomId);
            msg.put(KeyType.ROLENAME, frame.getSelectedRoleName());
            SocketClient.sendMessage(msg);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // 根据准备状态决定背景色
            Color base = ColorType.button1;
            g2.setColor(prepared ? base.darker() : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

            // 文字居中
            super.paintComponent(g2);
            g2.dispose();
        }
    }
}
