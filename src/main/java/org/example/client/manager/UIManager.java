package org.example.client.manager;

import org.example.client.gui.*;
import org.example.common.constant.PageConstants;

public class UIManager {
    private static UIManager instance;
    private GameClientFrame frame;

    private LoginPanel loginPanel;
    private RegisterPanel registerPanel;
    private ChangePasswordPanel changePasswordPanel;
//    private final Map<String, JPanel> pageMap = new HashMap<>();

    private UIManager() {}

    public static UIManager getInstance() {
        if (instance == null) {
            instance = new UIManager();
        }
        return instance;
    }

    public void init(GameClientFrame frame) {
        this.frame = frame;

        loginPanel = new LoginPanel(frame);
        registerPanel = new RegisterPanel(frame);
        changePasswordPanel = new ChangePasswordPanel(frame);
//        lobbyPanel.setOpaque(true);
//        lobbyPanel = new LobbyPanel(frame);

        frame.addPage(PageConstants.LOGIN, loginPanel);
        frame.addPage(PageConstants.REGISTER, registerPanel);
        frame.addPage(PageConstants.CHANGE_PASSWORD, changePasswordPanel);
        //frame.addPage(PageConstants.LOBBY, lobbyPanel);
        //showPage(PageConstants.LOBBY);
    }

    public void showPage(String name) {
        if (frame != null) {
            frame.showPage(name);
        }
    }

    //清空输入框
    public void clearLoginFields() {
        if (loginPanel != null) {
            loginPanel.clearFields();
        }
    }

    public void clearRegisterFields() {
        if (registerPanel != null) {
            registerPanel.clearFields();
        }
    }

    public void clearChangePasswordFields() {
        if (changePasswordPanel != null) {
            changePasswordPanel.clearField();
        }
    }

    public LoginPanel getLoginPanel() {
        return loginPanel;
    }

    public RegisterPanel getRegisterPanel() {
        return registerPanel;
    }

    public ChangePasswordPanel getChangePasswordPanel() {
        return changePasswordPanel;
    }
}
