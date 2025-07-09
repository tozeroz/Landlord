package org.example.client.gui;

import javax.swing.*;
import java.awt.*;

public class RoundedButton extends JButton {
    private final int radius;
    private Color backgroundColor;

    public RoundedButton(String text, int radius) {
        this(text, radius, new Color(0, 122, 204, 200)); // 默认蓝色
    }

    public RoundedButton(String text, int radius, Color backgroundColor) {
        super(text);
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("微软雅黑", Font.BOLD, 18));
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(backgroundColor);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        super.paintComponent(g2);
        g2.dispose();
    }
}