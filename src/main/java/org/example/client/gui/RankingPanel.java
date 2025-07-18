package org.example.client.gui;

import org.example.common.constant.PageConstants;
import org.example.common.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
//import java.awt.*;

import java.awt.*;
import java.util.List;

import static org.example.client.util.MusicManager.playButtonSound;

public class RankingPanel extends BackgroundPanel{
    private JTable coinTable;
    private JTable winTable;

    private DefaultTableModel coinModel;
    private DefaultTableModel winModel;

    public RankingPanel(GameClientFrame frame) {
        super("/images/background3.jpg"); // 使用统一背景
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // 金币排序表格
        coinModel = new DefaultTableModel(new Object[]{"序号", "用户名", "金币"}, 0);
        coinTable = new JTable(coinModel);
        JScrollPane coinScrollPane = new JScrollPane(coinTable);
        tabbedPane.addTab("金币排行榜", coinScrollPane);

        // 胜局排序表格
        winModel = new DefaultTableModel(new Object[]{"序号", "用户名", "胜利局数"}, 0);
        winTable = new JTable(winModel);
        JScrollPane winScrollPane = new JScrollPane(winTable);
        tabbedPane.addTab("胜利排行榜", winScrollPane);

        add(tabbedPane, BorderLayout.CENTER);

        // 返回按钮
        RoundedButton backBtn = new RoundedButton("返回大厅", 20, 120, 40, new Color(80, 30, 185, 180));
        backBtn.addActionListener(e -> {
            playButtonSound();
            frame.showPage(PageConstants.LOBBY);
        });

        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        backPanel.setOpaque(false);
        backPanel.add(backBtn);
        add(backPanel, BorderLayout.NORTH);
    }

    // 以下两个方法供 MessageHandler 调用来刷新数据
    public void updateCoinRanking(List<User> userList) {
        coinModel.setRowCount(0); // 清空
        int index = 1;
        for (User user : userList) {
            coinModel.addRow(new Object[]{index++, user.getUsername(), user.getMoney()});
        }
    }

    public void updateWinRanking(List<User> userList) {
        winModel.setRowCount(0);
        int index = 1;
        for (User user : userList) {
            winModel.addRow(new Object[]{index++, user.getUsername(), user.getWinCount()});
        }
    }
}
