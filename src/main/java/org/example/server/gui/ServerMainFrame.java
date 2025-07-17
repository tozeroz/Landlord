package org.example.server.gui;

import javax.swing.*;
import java.awt.*;

public class ServerMainFrame extends JFrame {
    public ServerMainFrame(){
        setTitle("后台管理系统");
        setSize(700,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabbedPane =new JTabbedPane();

        //向窗格中添加标签页
        tabbedPane.addTab("连接管理", new ConnectionPanel());
//        tabbedPane.addTab("账户管理", new UserPanel());
//        tabbedPane.addTab("控制台输出", new ConsolePanel());

//        // 设置第一个标签页的背景和字体颜色
//        tabbedPane.setBackgroundAt(0, new Color(94, 48, 150));
//        tabbedPane.setForegroundAt(0, Color.WHITE);
//
//// 设置第二个标签页样式
//        tabbedPane.setBackgroundAt(1, new Color(200, 200, 200));
//        tabbedPane.setForegroundAt(1, Color.BLACK);
//
//        JLabel customTab = new JLabel("⚙ 设置");
//        customTab.setOpaque(true);
//        customTab.setBackground(new Color(94, 48, 150));
//        customTab.setForeground(Color.WHITE);
//        customTab.setFont(new Font("微软雅黑", Font.BOLD, 14));
//        customTab.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
//
//        tabbedPane.addTab(null, new JPanel());  // 占位
//        tabbedPane.setTabComponentAt(0, customTab);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void start(){
        new ServerMainFrame().setVisible(true);
    }
}
