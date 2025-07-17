package org.example.client.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;

public class RoundedButton extends JButton {
    private final int radius;
    private Color backgroundColor;
    private Color hoverColor;
    private Color pressedColor;
    private boolean hovered = false;
    private boolean pressed = false;

    public RoundedButton(String text, int radius) {
        this(text, radius, new Color(0, 122, 204, 200)); // 默认蓝色
    }

    public RoundedButton(String text, int radius, Color backgroundColor) {
        this(text, radius, backgroundColor,
                backgroundColor.brighter(), // 悬停颜色（更亮）
                backgroundColor.darker());   // 按下颜色（更暗）
    }

    public RoundedButton(String text, int radius, Color backgroundColor,
                         Color hoverColor, Color pressedColor) {
        super(text);
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;

        initButton();
        addMouseListeners();
    }

    // 可指定尺寸的构造函数
    public RoundedButton(String text, int radius, int width, int height, Color backgroundColor) {
        this(text, radius, width, height, backgroundColor,
                backgroundColor.brighter(),
                backgroundColor.darker());
    }

    public RoundedButton(String text, int radius, int width, int height,
                         Color backgroundColor, Color hoverColor, Color pressedColor) {
        super(text);
        this.radius = radius;
        this.backgroundColor = backgroundColor;
        this.hoverColor = hoverColor;
        this.pressedColor = pressedColor;

        Dimension size = new Dimension(width, height);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
        setSize(size);

        initButton();
        addMouseListeners();
    }

    private void initButton() {
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("微软雅黑", Font.BOLD, 18));
    }

    private void addMouseListeners() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                pressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public void setBackgroundColor(Color color) {
        this.backgroundColor = color;
        this.hoverColor = color.brighter();
        this.pressedColor = color.darker();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 确定当前状态的颜色
        Color currentColor;
        if (pressed) {
            currentColor = pressedColor;
        } else if (hovered) {
            currentColor = hoverColor;
        } else {
            currentColor = backgroundColor;
        }

        // 绘制圆角背景
        g2.setColor(currentColor);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // 绘制文字（居中）
        FontMetrics fm = g2.getFontMetrics();
        Rectangle2D textBounds = fm.getStringBounds(getText(), g2);

        int textX = (int) ((getWidth() - textBounds.getWidth()) / 2);
        int textY = (int) ((getHeight() - textBounds.getHeight()) / 2 + fm.getAscent());

        g2.setColor(getForeground());
        g2.setFont(getFont());
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }

    // 添加阴影效果（可选）
    @Override
    protected void paintBorder(Graphics g) {
        if (hovered) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 绘制发光效果
            g2.setColor(new Color(255, 255, 255, 80));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, radius, radius);

            g2.dispose();
        }
    }
}
//package org.example.client.gui;
//
//import javax.swing.*;
//import java.awt.*;
//
//public class RoundedButton extends JButton {
//    private final int radius;
//    private Color backgroundColor;
//
//    public RoundedButton(String text, int radius) {
//        this(text, radius, new Color(0, 122, 204, 200)); // 默认蓝色
//    }
//
//    public RoundedButton(String text, int radius, Color backgroundColor) {
//        super(text);
//        this.radius = radius;
//        this.backgroundColor = backgroundColor;
//        setContentAreaFilled(false);
//        setBorderPainted(false);
//        setFocusPainted(false);
//        setOpaque(false);
//        setForeground(Color.WHITE);
//        setFont(new Font("微软雅黑", Font.BOLD, 18));
//    }
//
//    //可指定尺寸
//    public RoundedButton(String text, int radius, int width, int height, Color backgroundColor) {
//        super(text);
//        this.radius = radius;
//        this.backgroundColor = backgroundColor;
//
//        Dimension size = new Dimension(width, height);
//
//        setPreferredSize(size);
//        setMinimumSize(size);
//        setMaximumSize(size);
//        setSize(size);
//        setContentAreaFilled(false);
//        setBorderPainted(false);
//        setFocusPainted(false);
//        setOpaque(false);
//        setForeground(Color.WHITE);
//        setFont(new Font("微软雅黑", Font.BOLD, 22));
//    }
//
//    public void setBackgroundColor(Color color) {
//        this.backgroundColor = color;
//    }
//
//    @Override
//    protected void paintComponent(Graphics g) {
//        Graphics2D g2 = (Graphics2D) g.create();
//
//        // 开启抗锯齿
//        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
//
////        // 清除背景（很关键，否则会叠图）
////        g2.setComposite(AlphaComposite.Clear);
////        g2.fillRect(0, 0, getWidth(), getHeight());
////
////        // 重新绘制圆角背景
////        g2.setComposite(AlphaComposite.SrcOver);
////        g2.setColor(backgroundColor);
////        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
//        // 用透明色填充背景（防止残影，但不导致黑底）
//        g2.setColor(new Color(0, 0, 0, 0)); // 完全透明
//        g2.fillRect(0, 0, getWidth(), getHeight());
//
//        // 绘制圆角背景
//        g2.setColor(backgroundColor);
//        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
//        // 绘制文字
//        FontMetrics fm = g2.getFontMetrics();
//        int textWidth = fm.stringWidth(getText());
//        int textHeight = fm.getAscent();
//        int x = (getWidth() - textWidth) / 2;
//        int y = (getHeight() + textHeight) / 2 - 2;
//
//        g2.setColor(getForeground());
//        g2.setFont(getFont());
//        g2.drawString(getText(), x, y);
//
//        g2.dispose();
//    }
//}