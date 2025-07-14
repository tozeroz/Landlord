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

    //可指定尺寸
    public RoundedButton(String text, int radius, int width, int height, Color backgroundColor) {
        super(text);
        this.radius = radius;
        this.backgroundColor = backgroundColor;

        Dimension size = new Dimension(width, height);

        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
        setSize(size);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("微软雅黑", Font.BOLD, 22));
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // 开启抗锯齿
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

//        // 清除背景（很关键，否则会叠图）
//        g2.setComposite(AlphaComposite.Clear);
//        g2.fillRect(0, 0, getWidth(), getHeight());
//
//        // 重新绘制圆角背景
//        g2.setComposite(AlphaComposite.SrcOver);
//        g2.setColor(backgroundColor);
//        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        // 用透明色填充背景（防止残影，但不导致黑底）
        g2.setColor(new Color(0, 0, 0, 0)); // 完全透明
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 绘制圆角背景
        g2.setColor(backgroundColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
        // 绘制文字
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(getText());
        int textHeight = fm.getAscent();
        int x = (getWidth() - textWidth) / 2;
        int y = (getHeight() + textHeight) / 2 - 2;

        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(getText(), x, y);

        g2.dispose();
    }
}