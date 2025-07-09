package org.example.client.gui;

import javax.swing.*;
import java.awt.*;

//可自动缩放背景图的面板
public class BackgroundPanel extends JPanel {
    private Image background;

    public BackgroundPanel(String imagePath) {
        ImageIcon icon = new ImageIcon(imagePath);
        this.background = icon.getImage();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            //背景图响应式绘制
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
