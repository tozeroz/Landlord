package org.example.server;

import org.example.server.gui.ServerMainFrame;
import org.example.server.net.ServerSocketMain;

import javax.swing.*;

public class ServerMain {
    public static void main(String[] args) {
        System.out.println("服务器正在启动...");
        ServerSocketMain.start();

        //启动GUI
        SwingUtilities.invokeLater(() -> {
            ServerMainFrame.start();
        });
    }
}
