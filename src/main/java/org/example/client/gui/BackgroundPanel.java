package org.example.client.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

//可自动缩放背景图的面板
public class BackgroundPanel extends JPanel {
    private Image background;

    public BackgroundPanel(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        System.out.println("加载路径: " + url); //
        if (url != null) {
            System.out.println("图片加载成功: " + url);
            ImageIcon icon = new ImageIcon(url);
            this.background = icon.getImage();
        } else {
            System.err.println("背景图片加载失败：" + resourcePath);
        }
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
