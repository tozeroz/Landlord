package org.example.client.gui;

import org.example.client.net.ClientReceiverThread;
import org.example.client.net.SocketClient;
import org.example.common.model.GameMessage;
import org.example.common.constant.PageConstants;
import org.example.client.manager.UIManager;
import org.example.common.model.User;

import javax.swing.*;
import java.awt.*;
import java.net.DatagramSocket;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.example.client.util.MusicManager.playWelcomeSound;

public class GameClientFrame extends JFrame {
    private static GameClientFrame instance = null; //单例引用
    private CardLayout cardLayout = null;
    private JPanel mainPanel = null;
    private User currentUser = null;
    private final Map<String, JPanel> pageMap = new HashMap<>();

    public GameClientFrame() {
        instance = this;
        setTitle("斗地主 - 联机版");

        URL imageUrl = getClass().getResource("/images/background1.jpg");
        if (imageUrl == null) {
            JOptionPane.showMessageDialog(null, "图片加载失败！");
            return;
        }
        ImageIcon bgIcon = new ImageIcon(imageUrl);
        int width = 900;
        int height = 580;
        System.out.println(width + " " + height);
        setSize(width, height);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    public static GameClientFrame getInstance(){
        return instance;
    }
    private void initUI(){
        cardLayout  = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        //加载初始页面与背景图片
        JPanel welcomePanel = createWelcomePanel();
        welcomePanel.setLayout(null);
        mainPanel.add(welcomePanel, PageConstants.WELCOME);

        // 初始化 UIManager 并注册所有页面
        UIManager.getInstance().init(this);

        add(mainPanel);
    }

    private JPanel createWelcomePanel(){
        //背景图
        BackgroundPanel panel = new BackgroundPanel("/images/background1.jpg");
        panel.setLayout(null);

        JButton loginBtn = new RoundedButton("登录", 25);
        loginBtn.setBounds(270, 380, 120, 50);
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 22));
        loginBtn.setBackground(new Color(0, 122, 204, 180));//带透明度的蓝色
        loginBtn.addActionListener(e -> showPage(PageConstants.LOGIN));
        panel.add(loginBtn);

        JButton registerBtn = new RoundedButton("注册", 25);
        registerBtn.setBounds(440, 380, 120, 50);
        registerBtn.setFont(new Font("微软雅黑", Font.BOLD, 22));
        registerBtn.setBackground(new Color(0, 122, 204, 180));//带透明度的蓝色
        registerBtn.addActionListener(e -> showPage(PageConstants.REGISTER));
        panel.add(registerBtn);

        playWelcomeSound();
        return panel;
    }


    public void addPage(String pageName, JPanel panel){

        mainPanel.add(panel, pageName);
        pageMap.put(pageName, panel);        // 同时存入 pageMap，供 getPage 使用
    }

    public void showPage(String pageName){
        cardLayout.show(mainPanel, pageName);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        System.out.println("setCurrentUser" + this.currentUser.toString());
    }

    public User getCurrentUser() {
        if(this.currentUser == null){
            return null;
        }else {
            System.out.println("getCurrentUser"+this.currentUser.toString());
            return this.currentUser;
        }
    }

    public void refreshSelectRolePanel() {
        // 重新创建 SelectRolePanel 并替换页面
        SelectRolePanel newPanel = new SelectRolePanel(this);
        addPage(PageConstants.SELECT_ROLE, newPanel);
        showPage(PageConstants.SELECT_ROLE);
    }

    public JPanel getPage(String pageName) {
        JPanel panel = pageMap.get(pageName);
        if (panel == null) {
            System.err.println("[警告] 页面未找到: " + pageName);
        }
        return pageMap.get(pageName);
    }
    //转发角色名
    public String getSelectedRoleName() {
        JPanel panel = pageMap.get(PageConstants.SELECT_ROLE2);
        if (panel instanceof SelectRolePanel selectRolePanel) {
            return selectRolePanel.getSelectedRoleName();
        }
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                SocketClient.connect("127.0.0.1", 8888);


                // 加一条初始化消息，避免服务器空等出错
                GameMessage hello = new GameMessage("HELLO");
                SocketClient.sendMessage(hello);

                // 启动接收线程
                new Thread(new ClientReceiverThread()).start();

                new GameClientFrame().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace(); // 打印异常日志
                JOptionPane.showMessageDialog(null, "无法连接服务器: " + e.getMessage());
                System.exit(1);
            }
        });
    }

}
