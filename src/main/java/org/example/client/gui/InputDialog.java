package org.example.client.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class InputDialog extends JDialog {
    private JTextField inputField;
    private String result;

    public InputDialog(JFrame parent, String title, String message) {
        super(parent, title, true);
        setUndecorated(true);
        setLayout(new BorderLayout());
        setSize(380, 220);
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
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        titleLabel.setForeground(new Color(136, 222, 249));
        titleLabel.setBounds(15, 5, 200, 30);
        contentPanel.add(titleLabel);

        // 消息内容
        JLabel messageLabel = new JLabel("<html><center>" + message + "</center></html>", SwingConstants.CENTER);
        messageLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        messageLabel.setForeground(new Color(147, 130, 253));
        messageLabel.setBounds(20, 40, 320, 40);
        contentPanel.add(messageLabel);

        // 输入框
        inputField = new JTextField();
        inputField.setFont(new Font("微软雅黑", Font.PLAIN, 18));
        inputField.setBounds(50, 90, 260, 40);
        inputField.setBackground(new Color(70, 30, 120));
        inputField.setForeground(Color.WHITE);
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(BorderFactory.createLineBorder(new Color(147, 130, 253), 2));
        contentPanel.add(inputField);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBounds(80, 140, 200, 40);
        contentPanel.add(buttonPanel);

        // 确定按钮
        JButton okBtn = new RoundedButton("确定", 30, new Color(0, 186, 244));
        okBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        okBtn.setForeground(Color.WHITE);
        okBtn.setBorder(BorderFactory.createEmptyBorder());
        okBtn.addActionListener(e -> {
            result = inputField.getText();
            dispose();
        });
        buttonPanel.add(okBtn);

        // 取消按钮
        JButton cancelBtn = new RoundedButton("取消", 30, new Color(239, 82, 138));
        cancelBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder());
        cancelBtn.addActionListener(e -> {
            result = null;
            dispose();
        });
        buttonPanel.add(cancelBtn);

        // 添加键盘监听
        inputField.addActionListener(e -> {
            result = inputField.getText();
            dispose();
        });
    }

    public String getResult() {
        return result;
    }

    public static String showInputDialog(JFrame parent, String title, String message) {
        InputDialog dialog = new InputDialog(parent, title, message);
        dialog.setVisible(true);
        return dialog.getResult();
    }

    // 圆角按钮实现
    private static class RoundedButton extends JButton {
        private int radius;
        private Color backgroundColor;

        public RoundedButton(String text, int radius, Color bgColor) {
            super(text);
            this.radius = radius;
            this.backgroundColor = bgColor;
            setContentAreaFilled(false);
            setFocusPainted(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 绘制背景（悬停效果）
            if (getModel().isPressed()) {
                g2.setColor(backgroundColor.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(backgroundColor.brighter());
            } else {
                g2.setColor(backgroundColor);
            }
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

            // 绘制文字
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);

            g2.dispose();
        }
    }

    // 圆角面板实现
    private static class RoundedPanel extends JPanel {
        private int radius;

        public RoundedPanel(int radius) {
            super();
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        }
    }
}
