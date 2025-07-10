package org.example.server;

import org.example.server.net.ServerSocketMain;

public class ServerMain {
    public static void main(String[] args) {
        System.out.println("服务器正在启动...");
        ServerSocketMain.start();
    }
}
