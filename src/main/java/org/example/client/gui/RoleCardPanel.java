package org.example.client.gui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class RoleCardPanel extends JPanel {
    private String imagePath;    // 图片路径
    private ImageIcon imageIcon; // 图片资源

    public RoleCardPanel(String imagePath) {
        this.imagePath = imagePath;

        // 尝试加载资源路径
        URL imageURL = getClass().getResource(imagePath);
        if (imageURL != null) {
            this.imageIcon = new ImageIcon(imageURL);
        } else {
            System.err.println("角色图片未找到: " + imagePath);
        }

        setPreferredSize(new Dimension(960, 640));
    }

    // 新增方法：用于外部获取图片路径
    public String getImagePath() {
        return imagePath;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (imageIcon != null) {
            g.drawImage(imageIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }
}