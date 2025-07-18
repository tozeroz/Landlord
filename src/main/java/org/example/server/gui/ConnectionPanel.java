package org.example.server.gui;

import org.example.server.controller.OnlineUserManager;
import org.example.server.model.OnlineUser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ConnectionPanel extends JPanel {
    private JTable table;//显示用户信息的表格
    private DefaultTableModel tableModel;//表格模型，动态添加行

    public ConnectionPanel(){
        System.out.println("ConnectionPanel 已加载");

        setLayout(new GridBagLayout());
        setBackground(new Color(245, 250, 255));
        GridBagConstraints gbc = new GridBagConstraints();
//        setLayout(new BorderLayout());

        JLabel title = new JLabel("当前在线用户");
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(20, 10, 10, 10);
        add(title, gbc);

        //表格
        String[] columns = {"用户名", "IP地址", "连接时间"};
        tableModel = new DefaultTableModel(columns, 0);//初始化表格
        table = new JTable(tableModel);
        table.setBackground(new Color(250,248,239));

        JScrollPane scrollPane = new JScrollPane(table);
//        add(title, BorderLayout.NORTH);
//        add(scrollPane, BorderLayout.CENTER);

        gbc.gridy++;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.gridwidth = 2;
        add(scrollPane, gbc);

        // 初次加载
        refreshTable();

        //每三秒刷新表格
        Timer timer = new Timer(3000, e -> refreshTable());
        timer.start();//启动定时器
    }

    private void refreshTable(){
        java.util.List<OnlineUser> users = OnlineUserManager.getUsers();//获取在线用户列表
        //System.out.println("当前在线人数：" + users.size());


        tableModel.setRowCount(0);//清空表格(删除所有行)避免重复添加

        for(OnlineUser user : users){
            tableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getIp(),
                    user.getConnetTime().toString()
            });
        }
    }
}
