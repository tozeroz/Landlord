package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.client.manager.UIManager;
import org.example.common.constant.ColorType;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.model.GameMessage;

import javax.swing.*;
import java.awt.*;

import static org.example.client.util.MusicManager.playButtonSound;

public class LoginPanel extends BackgroundPanel{
    private final GameClientFrame parent;
    private JPasswordField passwordField = new JPasswordField(15);
    private JTextField usernameField = new JTextField(15);

    public LoginPanel(GameClientFrame frame) {
        super("/images/background2.1.jpg");
        this.parent = frame;
        setLayout(null);

        add(createLoginForm());
    }

    private JPanel createLoginForm() {
        // Panel2：中间的登录面板
        RoundedPanel formPanel = new RoundedPanel(25);
        formPanel.setBounds(243, 70, 400, 400);
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(ColorType.bk1);


        //标签设置
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0); // 所有组件统一边距
        gbc.anchor = GridBagConstraints.WEST; // 默认左对齐

        JLabel title = new JLabel("登录");
        title.setFont(new Font("微软雅黑", Font.BOLD, 40));
        title.setForeground(new Color(136, 222, 249));

        // 放置标题（跨两列居中）
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 30, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(title, gbc);

        //设置标签大小
        Dimension labelSize = new Dimension(95, 25); // 标签宽度一致

        // 用户名标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.WEST;
        JLabel usernameLabel = new JLabel("用户名：");
        usernameLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        usernameLabel.setForeground(new Color(147, 130, 253));
        usernameLabel.setPreferredSize(labelSize);
        formPanel.add(usernameLabel, gbc);

        // 用户名输入框

        //usernameField.setBorder(new RoundedBorder(15));
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251))); // 修改边框样式
        usernameField.setBackground(new Color(234, 241, 255));
        gbc.gridx = 1;
        gbc.insets = new Insets(10, 5, 10, 50);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(usernameField, gbc);

        // 密码标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel passwordLabel = new JLabel("密码：");
        passwordLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        passwordLabel.setForeground(new Color(147, 130, 253));
        passwordLabel.setPreferredSize(labelSize);
        formPanel.add(passwordLabel, gbc);

        // 密码输入框

        passwordField.setBackground(new Color(234, 241, 255));
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.insets = new Insets(10, 5, 10, 50);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(passwordField, gbc);

        // 登录按钮（居中）
        JButton loginBtn = new RoundedButton("登录", 30, new Color(0, 186, 244));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridy++;
        gbc.gridy++;
        gbc.gridx = 1;
        //gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 10, 10, 50); // 给左右留点空白
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(loginBtn, gbc);

        // 返回按钮
        JButton backBtn = new RoundedButton("返回", 30, new Color(239, 82, 138));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridx = 0;
        //gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 50, 10, 10); // 给左右留点空白
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(backBtn, gbc);

        // 注册跳转按钮
        JButton goRegisterBtn = new JButton("没有账号？点击注册");
        goRegisterBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        goRegisterBtn.setBorderPainted(false);
        goRegisterBtn.setForeground(new Color(139, 202, 249));
        goRegisterBtn.setContentAreaFilled(false);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 100, 3, 100);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(goRegisterBtn, gbc);

        // 跳转按钮
        JButton goReviseBtn = new JButton("忘记密码？点击修改");
        goReviseBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        goReviseBtn.setBorderPainted(false);
        goReviseBtn.setForeground(new Color(139, 202, 249));
        goReviseBtn.setContentAreaFilled(false);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(2, 100, 10, 100);
        gbc.gridy++;
        formPanel.add(goReviseBtn, gbc);

        //按钮监听
        backBtn.addActionListener(e -> {
            playButtonSound();
            UIManager.getInstance().showPage(PageConstants.WELCOME);

           // parent.showPage(PageConstants.WELCOME);
        });
        // 跳转注册页面
        goRegisterBtn.addActionListener(e -> {
            playButtonSound();
            parent.showPage(PageConstants.REGISTER);

        });
        // 跳转修改密码页面
        goReviseBtn.addActionListener(e -> {
            playButtonSound();
            parent.showPage(PageConstants.CHANGE_PASSWORD);

        });

        loginBtn.addActionListener(e -> {
            playButtonSound();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                TipDialog.showMessage(GameClientFrame.getInstance(), "请输入用户名和密码");
                return;
            }

            // 构造 GameMessage 并发送
            GameMessage msg = new GameMessage(MessageType.LOGIN);
            msg.put(KeyType.USERNAME, username);
            msg.put(KeyType.PASSWORD, password);

            SocketClient.sendMessage(msg);
        });
        return formPanel;
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }
}

