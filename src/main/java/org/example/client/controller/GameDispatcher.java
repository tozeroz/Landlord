package org.example.client.controller;

import org.example.common.GameMessage;
import org.example.common.KeyType;
import org.example.common.MessageType;

import javax.swing.*;

//客户端消息分发中心
public class GameDispatcher {
    private static final GameDispatcher instance = new GameDispatcher();

    public static GameDispatcher getInstance(){
        return instance;
    }

    public void dispatch(GameMessage response){
        String type = response.getType();

        if ("LOGIN_RESULT".equals(type)) {
            String status = response.getString(KeyType.STATUS);
            String message = response.getString(KeyType.PANELMESSAGE);
            JOptionPane.showMessageDialog(null, message);
            if ("SUCCESS".equals(status)) {
                // 进入大厅界面等逻辑...
            }
        } else if ("REGISTER_RESULT".equals(type)) {
            String status = response.getString("status");
            String message = response.getString("message");
            JOptionPane.showMessageDialog(null, message);
        }
    }

}
