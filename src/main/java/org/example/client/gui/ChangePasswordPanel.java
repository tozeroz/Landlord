package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.common.model.GameMessage;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;

import javax.swing.*;
import java.awt.*;

public class ChangePasswordPanel extends BackgroundPanel{
    private final GameClientFrame parent;
    private JTextField usernameField = new JTextField(20);
    private JTextField emailField = new JTextField(20);
    private JTextField codeField = new JTextField(20);
    private JPasswordField comfirmField = new JPasswordField(20);

    public ChangePasswordPanel(GameClientFrame frame) {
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

        JLabel title = new JLabel("修改密码");
        title.setFont(new Font("微软雅黑", Font.BOLD, 40));
        title.setForeground(new Color(136, 222, 249));

        // 放置标题（跨两列居中）
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(20, 10, 30, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(title, gbc);

        //设置标签大小
        Dimension labelSize = new Dimension(50, 25); // 标签宽度一致

        // 用户名标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.weightx = 0.8;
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
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 0, 10, 10);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(usernameField, gbc);

        // 邮箱标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel emaiLabel = new JLabel("邮箱：");
        emaiLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        emaiLabel.setForeground(new Color(147, 130, 253));
        emaiLabel.setPreferredSize(labelSize);
        formPanel.add(emaiLabel, gbc);

        // 邮箱输入框

        emailField.setBackground(new Color(234, 241, 255));
        emailField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.weightx = 2;
        gbc.insets = new Insets(10, 0, 10, 10);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(emailField, gbc);

        // 发送按钮
        JButton sendBtn = new RoundedButton("发送", 30,new Color(239, 82, 138));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridx = 2;
        gbc.weightx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        gbc.insets = new Insets(20, 5, 10, 10); // 给左右留点空白
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(sendBtn, gbc);

        // 验证码标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel codeLabel = new JLabel("验证码：");
        codeLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        codeLabel.setForeground(new Color(147, 130, 253));
        codeLabel.setPreferredSize(labelSize);
        formPanel.add(codeLabel, gbc);

        // 验证码输入框

        codeField.setBackground(new Color(234, 241, 255));
        codeField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.weightx = 2;
        gbc.insets = new Insets(10, 0, 10, 10);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(codeField, gbc);

        // 新的密码标签
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(10, 50, 10, 5);
        gbc.anchor = GridBagConstraints.EAST;
        JLabel confirmLabel = new JLabel("新密码：");
        confirmLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        confirmLabel.setForeground(new Color(147, 130, 253));
        confirmLabel.setPreferredSize(labelSize);
        formPanel.add(confirmLabel, gbc);

        // 新密码输入框

        comfirmField.setBackground(new Color(234, 241, 255));
        comfirmField.setBorder(BorderFactory.createLineBorder(new Color(148, 126, 251)));
        gbc.gridx = 1;
        gbc.weightx = 2;
        gbc.insets = new Insets(10, 0, 10, 10);
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(comfirmField, gbc);

        //确定按钮
        JButton loginBtn = new RoundedButton("确定", 30,new Color(0, 186, 244));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridy++;
        gbc.gridy++;
        gbc.gridx = 1;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 2;
        gbc.insets = new Insets(20, 20, 10, 20); // 给左右留点空白
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(loginBtn, gbc);

        // 返回按钮
        JButton backBtn = new RoundedButton("返回", 30,new Color(239, 82, 138));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFont(new Font("微软雅黑", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(20, 80, 10, 20); // 给左右留点空白
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(backBtn, gbc);

        backBtn.addActionListener(e ->{
            parent.showPage(PageConstants.LOGIN);
        });

        sendBtn.addActionListener(e ->{
           String username = usernameField.getText().trim();
           String email = emailField.getText().trim();

           if(username.isEmpty() || email.isEmpty()) {
               TipDialog.showMessage(GameClientFrame.getInstance(), "请输入用户名和邮箱");
               return;
           }

            // 构造 GameMessage 并发送
            GameMessage msg = new GameMessage(MessageType.SEND_EMAIL);
            msg.put(KeyType.USERNAME, username);
            msg.put(KeyType.PASSWORD,email);

            SocketClient.sendMessage(msg);
        });

        loginBtn.addActionListener(e ->{
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String code = codeField.getText().trim();
            String newPassword = comfirmField.getText().trim();

            if(username.isEmpty() || email.isEmpty() || code.isEmpty() || newPassword.isEmpty()) {
            TipDialog.showMessage(GameClientFrame.getInstance(), "请输入完整信息！");
            return;
            }
            if ( newPassword.length() < 6) {
                TipDialog.showMessage(GameClientFrame.getInstance(), "密码必须不少于六位！");
                return;
            }
            // 构造 GameMessage 并发送
            GameMessage msg = new GameMessage(MessageType.CHANGE_PASSWORD);
            msg.put(KeyType.USERNAME, username);
            msg.put(KeyType.PASSWORD,email);
            msg.put(KeyType.CODE, code);
            msg.put(KeyType.PASSWORD,newPassword);

            SocketClient.sendMessage(msg);
        });
        return formPanel;
    }

    public void clearField(){
        usernameField.setText("");
        emailField.setText("");
        comfirmField.setText("");
        codeField.setText("");
    }
}
