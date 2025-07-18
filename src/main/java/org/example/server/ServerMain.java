package org.example.server;

import org.example.server.gui.ServerMainFrame;
import org.example.server.net.ServerSocketMain;

import javax.swing.*;

public class ServerMain {
    public static void main(String[] args) {
        System.out.println("服务器正在启动...");
        new Thread(() -> ServerSocketMain.start(), "Network-Thread").start();
        System.out.println("网络线程已启动，准备打开 GUI...");

        SwingUtilities.invokeLater(() -> ServerMainFrame.start());
    }
}
