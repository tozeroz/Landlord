package org.example.client.gui;

import org.example.client.net.ClientReceiverThread;
import org.example.client.net.SocketClient;
import org.example.common.GameMessage;
import org.example.common.PageConstants;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class GameClientFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private String currentUser;

    public GameClientFrame() {
        setTitle("斗地主 - 联机版");

        URL imageUrl = getClass().getResource("/images/background1.jpg");
        if (imageUrl == null) {
            JOptionPane.showMessageDialog(null, "图片加载失败！");
            return;
        }
        ImageIcon bgIcon = new ImageIcon(imageUrl);
        int width = bgIcon.getIconWidth() / 2;
        int height = bgIcon.getIconHeight() / 2;
        System.out.println(width + " " + height);
        setSize(width, height);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI(){
        cardLayout  = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        //加载初始页面与背景图片
        JPanel welcomePanel = createWelcomePanel();
        welcomePanel.setLayout(null);

        LoginPanel loginPanel = new LoginPanel(this);
        RegisterPanel registerPanel = new RegisterPanel(this);

        mainPanel.add(welcomePanel, PageConstants.WELCOME);
        mainPanel.add(loginPanel, PageConstants.LOGIN);
        mainPanel.add(registerPanel, PageConstants.REGISTER);

        add(mainPanel);
    }

    private JPanel createWelcomePanel(){
        //背景图
        BackgroundPanel panel = new BackgroundPanel("src/main/resources/images/background1.jpg");
        panel.setLayout(null);

        JButton loginBtn = createRoundedButton("登录");
        loginBtn.setBounds(270, 380, 120, 50);
        loginBtn.addActionListener(e -> showPage(PageConstants.LOGIN));
        panel.add(loginBtn);

        JButton registerBtn = createRoundedButton("注册");
        registerBtn.setBounds(440, 380, 120, 50);
        registerBtn.addActionListener(e -> showPage(PageConstants.REGISTER));
        panel.add(registerBtn);

        return panel;
    }

    public JButton createRoundedButton(String text){
        JButton button = new JButton(text){
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();//绘制圆角矩形
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);//抗锯齿
                g2.setColor(new Color(0, 122, 204, 180));//带透明度的蓝色
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        button.setFont(new Font("微软雅黑", Font.BOLD, 22));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        return button;
    }

    public void addPage(String pageName, JPanel panel){
        mainPanel.add(panel, pageName);
    }

    public void showPage(String pageName){
        cardLayout.show(mainPanel, pageName);
    }

    public void setCurrentUser(String currentUser){
        this.currentUser = currentUser;
    }

    public String getCurrentUser() {
        return currentUser;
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
