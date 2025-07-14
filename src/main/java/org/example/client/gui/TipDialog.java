package org.example.client.gui;

import javax.swing.*;
import java.awt.*;

public class TipDialog extends JDialog {

    public TipDialog(JFrame parent,String message) {
        super(parent, "提示", true); // 模态对话框
        setUndecorated(true); // 去掉系统边框，便于自定义样式
        setLayout(new BorderLayout());
        setSize(380, 180);
        setLocationRelativeTo(parent);

        // 背景主面板 + 边框
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(147, 130, 253)); // 边框颜色
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
            }
        };
        wrapper.setBackground(new Color(94, 48, 150));
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(wrapper, BorderLayout.CENTER);

        // 内容面板
        JPanel contentPanel = new RoundedPanel(15);
        contentPanel.setBackground(new Color(94, 48, 150));
        contentPanel.setLayout(null);
        wrapper.add(contentPanel);

        // 标题标签
        JLabel titleLabel = new JLabel("提示");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(136, 222, 249));
        titleLabel.setBounds(15, 5, 200, 30);
        contentPanel.add(titleLabel);

//        // 关闭按钮
//        JButton closeBtn = new JButton("x");
//        closeBtn.setBounds(300, 20, 30, 30);
//        closeBtn.setBorderPainted(false);
//        closeBtn.setContentAreaFilled(false);
//        closeBtn.setFocusPainted(false);
//        closeBtn.setForeground(Color.WHITE);
//        closeBtn.setBackground(new Color(239, 82, 138));
//        closeBtn.setFont(new Font("微软雅黑", Font.BOLD, 15));
//
////        closeBtn.setForeground(Color.GRAY);
//        closeBtn.addActionListener(e -> dispose());
//        contentPanel.add(closeBtn);

        // 消息内容
        JLabel messageLabel = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        messageLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        messageLabel.setForeground(new Color(147, 130, 253));
        messageLabel.setBounds(20, 50, 320, 60);
        contentPanel.add(messageLabel);

        // 确定按钮
        JButton okBtn = new RoundedButton("确定", 30,new Color(0, 186, 244));
        okBtn.setBounds(130, 115, 100, 35);
        okBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        okBtn.setFocusPainted(false);
        okBtn.setBackground( new Color(0, 186, 244));
        okBtn.setForeground(Color.WHITE);
        okBtn.setBorder(BorderFactory.createEmptyBorder());
        okBtn.addActionListener(e -> dispose());
        contentPanel.add(okBtn);
    }

    // 带边框颜色重载
    public static void showMessage(JFrame parent, String message) {
       TipDialog dialog = new TipDialog(parent, message);
        dialog.setVisible(true);
    }
}