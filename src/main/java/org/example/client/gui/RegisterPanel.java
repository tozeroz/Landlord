package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.common.model.GameMessage;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;

import javax.swing.*;
import java.awt.*;

import static org.example.client.util.MusicManager.playButtonSound;

public class RegisterPanel extends BackgroundPanel{
    private final GameClientFrame parent;
    private JTextField usernameField = new JTextField(15);
    private JPasswordField passwordField = new JPasswordField(15);
    private JTextField emailField = new JTextField(15);
    private JPasswordField comfirmField = new JPasswordField(15);

    public RegisterPanel(GameClientFrame frame) {
        super("/images/background2.1.jpg");
        this.parent = frame;
        setLayout(null);

        add(createRegisterForm());
    }

    private JPanel createRegisterForm(){
        // Panel2：中间的面板
        RoundedPanel formPanel = new RoundedPanel(25);
        formPanel.setBounds(243, 70, 400, 400);
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(new Color(94, 48, 150));


        //标签设置
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0); // 所有组件统一边距
        gbc.anchor = GridBagConstraints.WEST; // 默认左对齐

        JLabel title = new JLabel("注册");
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
        gbc.anchor = GridBagConstraints.WEST;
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

        // 确认密码标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel confirmLabel = new JLabel("确认密码：");
        confirmLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        confirmLabel.setForeground(new Color(147, 130, 253));
        confirmLabel.setPreferredSize(labelSize);
        formPanel.add(confirmLabel, gbc);

        // 确认密码输入框

        comfirmField.setBackground(new Color(234, 241, 255));
        comfirmField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.insets = new Insets(10, 5, 10, 50);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(comfirmField, gbc);

        // 邮箱标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel emailLabel = new JLabel("qq邮箱：");
        emailLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        emailLabel.setForeground(new Color(147, 130, 253));
        emailLabel.setPreferredSize(labelSize);
        formPanel.add(emailLabel, gbc);

        // 邮箱输入框

        emailField.setBackground(new Color(234, 241, 255));
        emailField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.insets = new Insets(10, 5, 10, 50);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(emailField, gbc);

        // 注册按钮
        JButton registerBtn = new RoundedButton("注册", 30,new Color(0, 186, 244));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridy++;
        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 10, 10, 50); // 给左右留点空白
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(registerBtn, gbc);

        // 返回按钮
        JButton backBtn = new RoundedButton("返回", 30,new Color(239, 82, 138));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 50, 10, 10); // 给左右留点空白
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(backBtn, gbc);

        // 注册跳转按钮
        JButton goRegisterBtn = new JButton("已有账号？返回登录");
        goRegisterBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        goRegisterBtn.setBorderPainted(false);
        goRegisterBtn.setForeground(new Color(139, 202 ,249));
        goRegisterBtn.setContentAreaFilled(false);
        gbc.fill  = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 100, 3, 100);
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;

        formPanel.add(goRegisterBtn, gbc);

        backBtn.addActionListener(e ->{
            playButtonSound();
            parent.showPage(PageConstants.WELCOME);
        });
        goRegisterBtn.addActionListener( e->{
            playButtonSound();
            parent.showPage(PageConstants.LOGIN);
        });

        registerBtn.addActionListener(e ->{
            playButtonSound();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String email = emailField.getText().trim();
            String comfirm = comfirmField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || email == null || email.isEmpty()) {
                TipDialog.showMessage(GameClientFrame.getInstance(), "用户名、密码、邮箱不能为空！");
                return;
            }
            if (!email.matches("^[1-9]\\d{4,10}@qq\\.com$")) {
                TipDialog.showMessage(GameClientFrame.getInstance(), "暂时只支持 QQ 邮箱\n" + "请输入正确的 QQ 邮箱地址！");
                return;
            }

            if(!password.equals(comfirm)){
                TipDialog.showMessage(GameClientFrame.getInstance(), "两次输入密码不一致!");
                return;
            }

            GameMessage msg = new GameMessage(MessageType.REGISTER);
            msg.put("username", username);
            msg.put("password", password);
            msg.put("email", email);

            SocketClient.sendMessage(msg);
        });
        return formPanel;
    }

    public void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        emailField.setText("");
        comfirmField.setText("");
    }
}
