package org.example.client.controller;

import org.example.client.gui.GameClientFrame;
import org.example.client.gui.LobbyPanel;
import org.example.client.gui.TipDialog;
import org.example.client.manager.UIManager;
import org.example.common.GameMessage;
import org.example.common.KeyType;
import org.example.common.MessageType;
import org.example.common.PageConstants;
import org.example.server.controller.NotificationService;
import org.example.server.model.User;

import javax.swing.*;

//客户端消息分发中心
public class GameDispatcher {
    private static final GameDispatcher instance = new GameDispatcher();

    public static GameDispatcher getInstance(){
        return instance;
    }

    public void dispatch(GameMessage response){
        String type = response.getType();

        switch (type) {
            case MessageType.LOGIN_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("SUCCESS".equals(status)) {
                    String username = response.getString(KeyType.USERNAME);
                    String userId = response.getString(KeyType.USERID);
                    String password = response.getString(KeyType.PASSWORD);
                    String email = response.getString(KeyType.EMAIL);
                    int money = response.getInt(KeyType.MONEY);
                    int totalScore = response.getInt(KeyType.TOTALSCORE);
                    int winCount = response.getInt(KeyType.WINCOUNT);

                    User user = new User(userId, username, password, email, money);
                    user.setWinCount(winCount);
                    user.setTotalScore(totalScore);
                    System.out.println(user.toString());

                    // 保存当前用户到主框架
                    GameClientFrame.getInstance().setCurrentUser(user);

                    //登录成功后，创建并注册 LobbyPanel
                    LobbyPanel lobbyPanel = new LobbyPanel(GameClientFrame.getInstance());
                    GameClientFrame.getInstance().addPage(PageConstants.LOBBY, lobbyPanel);

                    // 切换页面
                    UIManager.getInstance().clearLoginFields();
                    UIManager.getInstance().showPage(PageConstants.LOBBY);
                }
                // 提示信息
                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }
            case MessageType.REGISTER_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("SUCCESS".equals(status)) {
                    UIManager.getInstance().clearRegisterFields();
                    UIManager.getInstance().showPage(PageConstants.WELCOME);
                }
                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }
            case MessageType.BACKUP_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("SUCCESS".equals(status)) {
                    UIManager.getInstance().showPage(PageConstants.WELCOME);
                }
                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }
            case MessageType.CHANGE_PASSWORD_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("SUCCESS".equals(status)) {
                    UIManager.getInstance().clearChangePasswordFields();
                    UIManager.getInstance().showPage(PageConstants.LOGIN);
                }
                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }

            case MessageType.SEND_EMAIL_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }

            case MessageType.PURCHASE_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }

            case MessageType.ERROR -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if(status=="ERROR"){
                    TipDialog.showMessage(GameClientFrame.getInstance(), message);
                }
            }
            default -> {
                // 其他消息类型处理
            }
        }
    }

}
