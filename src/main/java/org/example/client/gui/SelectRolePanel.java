package org.example.client.gui;

import org.example.client.net.SocketClient;
import org.example.client.role.RoleInfo;
import org.example.client.role.RoleState;
import org.example.common.model.GameMessage;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.constant.KeyType;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;

import static org.example.client.util.MusicManager.playButtonSound;


public class SelectRolePanel extends JPanel {

    private CardLayout cardLayout;                // 用于切换角色卡片
    private JPanel cardPanel;                     // 存放所有角色卡片的容器
    private final GameClientFrame frame;          // 主窗口引用
    private JPanel topPanel;
    private JButton exitBtn = createStyledButton("退出");

    private ArrayList<RoleInfo> roleInfos = new ArrayList<>(); // 保存所有角色信息
    private int currentIndex = 0;                 // 当前显示的角色索引
    private JButton actionButton;                 // 右下角操作按钮（选择/取消/购买）
    private String selectedRoleName = null;//当前选中的角色

    private final String[] mainRoles = {"rin", "buro", "marija", "amiya", "w"};
    private int mainIndex = 0; // 用于左右切换角色（初始是第一个角色）

    public SelectRolePanel(GameClientFrame frame) {
        this.frame = frame;
        setLayout(new OverlayLayout(this)); // 使用叠加布局，卡片在下，按钮在上

        // 初始化卡片布局和角色面板
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.setAlignmentX(0.0f);
        cardPanel.setAlignmentY(0.0f);
        cardPanel.setPreferredSize(new Dimension(900, 580));
        add(cardPanel); // 添加角色背景层

        // 添加所有角色卡片及其状态
        addRole("rin0", new RoleCardPanel("/characters/rin0.jpg"), RoleState.UNSELECTED);
        addRole("rin1", new RoleCardPanel("/characters/rin1.jpg"), RoleState.SELECTED);
        addRole("buro0", new RoleCardPanel("/characters/buro0.jpg"), RoleState.UNSELECTED);
        addRole("buro1", new RoleCardPanel("/characters/buro1.jpg"), RoleState.SELECTED);
        addRole("marija0", new RoleCardPanel("/characters/marija0.jpg"), RoleState.UNSELECTED);
        addRole("marija1", new RoleCardPanel("/characters/marija1.jpg"), RoleState.SELECTED);
        addRole("amiya0", new RoleCardPanel("/characters/amiya0.jpg"), RoleState.UNSELECTED);
        addRole("amiya1", new RoleCardPanel("/characters/amiya1.jpg"), RoleState.SELECTED);
        addRole("amiya2", new RoleCardPanel("/characters/amiya2.jpg"), RoleState.NOT_PURCHASED);
        addRole("w0", new RoleCardPanel("/characters/w0.jpg"), RoleState.UNSELECTED);
        addRole("w1", new RoleCardPanel("/characters/w1.jpg"), RoleState.SELECTED);
        addRole("w2", new RoleCardPanel("/characters/w2.jpg"), RoleState.NOT_PURCHASED);

//        // 添加顶部、中心和底部按钮面板
//        add(createTopPanel(), BorderLayout.NORTH);
//        add(createCenterPanel(), BorderLayout.CENTER);
//        add(createBottomPanel(), BorderLayout.SOUTH);
        JPanel buttons = buttonPanel();
        buttons.setAlignmentX(0.0f);  // 关键：靠左
        buttons.setAlignmentY(0.0f);  // 关键：靠上
        buttons.setOpaque(false);
        add(buttons);
        add(buttonPanel());

        //设置初始角色
        switchToMainRole(mainRoles[0]);

    }

    private JPanel buttonPanel(){
        // 使用边界布局作为根面板
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setOpaque(false);

        // 顶部面板
        topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.X_AXIS));
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(870, 70));

        // 添加“退出”按钮
        exitBtn.setMargin(new Insets(0, 0, 0, 0)); // 无边距
        exitBtn.setAlignmentX(Component.LEFT_ALIGNMENT); // 左对齐
        exitBtn.addActionListener(e -> {
            playButtonSound();
            frame.showPage(PageConstants.LOBBY);
        });

        topPanel.add(Box.createHorizontalStrut(5)); // 左边一点点间距（可选）
        topPanel.add(exitBtn);
        topPanel.add(Box.createHorizontalGlue()); // 剩余部分撑开

        rootPanel.add(topPanel, BorderLayout.NORTH);

        // === 2. 中间面板（左右切换按钮）===
        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.X_AXIS));
        centerPanel.setPreferredSize(new Dimension(870, 400)); // 重要：设置高度

        JButton leftBtn = createStyledButton("<");
        leftBtn.addActionListener(e -> {
            playButtonSound();
            switchToPreviousRole();
        });

        JButton rightBtn = createStyledButton(">");
        rightBtn.addActionListener(e -> {
            playButtonSound();
            switchToNextRole();
        });

        centerPanel.add(Box.createHorizontalStrut(20));
        centerPanel.add(leftBtn);
        centerPanel.add(Box.createHorizontalGlue());
        centerPanel.add(rightBtn);
        centerPanel.add(Box.createHorizontalStrut(20));

        rootPanel.add(centerPanel, BorderLayout.CENTER);

        //下
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.setPreferredSize(new Dimension(870, 100)); // 固定高度

        actionButton = createStyledButton("选择");
        actionButton.addActionListener(e -> {
            playButtonSound();
            handleActionButtonClick();
        });

        bottomPanel.add(actionButton);
        bottomPanel.add(Box.createHorizontalStrut(0));

        rootPanel.add(bottomPanel, BorderLayout.SOUTH);

        rootPanel.setOpaque(false);
        topPanel.setOpaque(false);
        centerPanel.setOpaque(false);
        bottomPanel.setOpaque(false);
        // rootPanel.setBackground(new Color(0, 255, 0)); // 显示绿色方便调试
        rootPanel.setAlignmentX(0.0f);  // 覆盖到面板左上角
        rootPanel.setAlignmentY(0.0f);  // 覆盖到面板左上角
        rootPanel.setMaximumSize(new Dimension(870, 540)); // ⚠ 尺寸必须一致！
        return rootPanel;
    }
    // 提供接口，允许子类添加按钮
    protected JPanel getTopPanel() {
        return topPanel;
    }

    protected JButton getExitBtn() {
        return exitBtn;
    }
    private void switchToNextRole() {
        mainIndex = (mainIndex + 1) % mainRoles.length;
        switchToMainRole(mainRoles[mainIndex]);
    }

    private void switchToPreviousRole() {
        mainIndex = (mainIndex - 1 + mainRoles.length) % mainRoles.length;
        switchToMainRole(mainRoles[mainIndex]);
    }

    //切换角色
    private void switchToMainRole(String roleBaseName) {
        String roleName = determineRoleState(roleBaseName);
        System.out.println("<UNK>" + roleName);
        switchToRole(roleName);
    }

    //切换到指定角色面板
    private void switchToRole(String roleName) {
        //查找角色索引
        for(int i = 0; i < roleInfos.size(); i++){
            if(roleInfos.get(i).getName().equals(roleName)){
                currentIndex = i;
                break;
            }
        }

        showCurrentRole();
    }

    public String getSelectedRoleName() {
        String roleBaseName;
        if(selectedRoleName.isEmpty() || selectedRoleName.equals("") || selectedRoleName == null){
          roleBaseName = "unselected";
        }
        roleBaseName = selectedRoleName.substring(0, selectedRoleName.length() - 1);
        return roleBaseName;
    }
    //确定角色状态
    private String determineRoleState(String roleBaseName) {
       //检查是否已经购买角色
        System.out.println("传递到determineRoleState的basename： " + roleBaseName);
        System.out.println("当前frame保存的user是否购买阿米娅：" + frame.getCurrentUser().getAmiya());
        if(roleBaseName.equals("amiya") && frame.getCurrentUser().getAmiya()){
            return "amiya0";
        }
        if(roleBaseName.equals("w") && frame.getCurrentUser().getW()){
            return "w0";
        }
        if(roleBaseName.equals("amiya") && !frame.getCurrentUser().getAmiya()){
            return "amiya2";
        }
        if(roleBaseName.equals("w") && !frame.getCurrentUser().getW()){
            return "w2";
        }

        //检查是否当前选中的角色
        if(selectedRoleName != null && selectedRoleName.startsWith(roleBaseName)){
            return roleBaseName + 1;
        }

        //默认未选中状态
        return roleBaseName + 0;
    }


    //设置角色状态
    private void setRoleState(String name, RoleState state) {
        for (RoleInfo info : roleInfos) {
            if (info.getName().equals(name)) {
                info.setState(state);
                break;
            }
        }
    }
    /**
     * 添加角色卡片信息
     */
    private void addRole(String name, RoleCardPanel panel, RoleState state) {
        // 检查资源是否存在
        URL url = getClass().getResource(panel.getImagePath());
        if (url == null) {
            System.err.println("资源未找到: " + panel.getImagePath());
        } else {
            System.out.println("加载成功: " + url.toExternalForm());
        }
        cardPanel.add(panel, name);
        roleInfos.add(new RoleInfo(name, panel, state));
    }

    /**
     * 显示当前角色页面
     */
    private void showCurrentRole() {
        RoleInfo info = roleInfos.get(currentIndex);
        cardLayout.show(cardPanel, info.getName());
        updateActionButton(info.getState());
    }

    /**
     * 根据角色状态更新右下角按钮文字
     */
    private void updateActionButton(RoleState state) {
        switch (state) {
            case SELECTED -> actionButton.setText("取消");
            case UNSELECTED -> actionButton.setText("选择");
            case NOT_PURCHASED -> actionButton.setText("购买");
        }
    }

    //处理不同右下角的事件
    private void handleActionButtonClick(){
        RoleInfo currentRole = roleInfos.get(currentIndex);
        String roleName = currentRole.getName();
        String roleBaseName = roleName.substring(0, roleName.length() - 1);

        //处理不同状态
        if(roleName.endsWith("0")){
            //选择角色
            selectRole(roleBaseName);
        }else if(roleName.endsWith("1")){
            //取消选择
            deselectRole(roleBaseName);
        }else if(roleName.endsWith("2")){
            // 购买角色
            purchaseRole(roleBaseName);
        }
    }

    private void selectRole(String roleBaseName) {
        //取消之前选中的角色
        if(selectedRoleName != null){
            String prevBase = selectedRoleName.substring(0, selectedRoleName.length() - 1);
            setRoleState(prevBase + "1", RoleState.SELECTED);
            setRoleState(prevBase + "0", RoleState.UNSELECTED);
        }

        // 选中新角色
        selectedRoleName = roleBaseName + "1";
        setRoleState(selectedRoleName, RoleState.SELECTED);
        setRoleState(roleBaseName + "0", RoleState.UNSELECTED);

        // 切换到选中状态
        switchToRole(selectedRoleName);
    }
    private void deselectRole(String roleBaseName) {
        selectedRoleName = null;
        setRoleState(roleBaseName + "1", RoleState.SELECTED);
        setRoleState(roleBaseName + "0", RoleState.UNSELECTED);
        switchToRole(roleBaseName + "0");
    }
    private void purchaseRole(String roleBaseName) {
        System.out.println("frame user money: " + frame.getCurrentUser().getMoney());
        if (frame.getCurrentUser().getMoney() >= 1000) {
            // 假设购买成功后服务器会通知客户端更新状态
            // 这里可以立即切换到未选中状态
            switchToRole(roleBaseName + "0");

            if(roleBaseName.equals("amiya") && !frame.getCurrentUser().getAmiya()){
                GameMessage msg = new GameMessage(MessageType.PURCHASE_AMIYA);
                msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
                msg.put(KeyType.MONEY, frame.getCurrentUser().getMoney());
                msg.put(KeyType.PURCHASE_TYPE, roleBaseName);

                SocketClient.sendMessage(msg);
            }
            if(roleBaseName.equals("w") && !frame.getCurrentUser().getW()){
                GameMessage msg = new GameMessage(MessageType.PURCHASE_W);
                msg.put(KeyType.USERNAME, frame.getCurrentUser().getUsername());
                msg.put(KeyType.MONEY, frame.getCurrentUser().getMoney());
                msg.put(KeyType.PURCHASE_TYPE, roleBaseName);

                SocketClient.sendMessage(msg);
            }

        } else {
            TipDialog.showMessage(frame, "余额不足！");
        }
    }

    /**
     * 创建一个透明按钮，用于界面按钮统一样式
     */
    private JButton createStyledButton(String text) {
        JButton btn = new JButton(text);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        //btn.setBackground(Color.BLACK);

//        // 临时去除透明效果，方便调试
//        btn.setOpaque(true); // 原来是 false
//        btn.setContentAreaFilled(true); // 原来是 false
//        btn.setBorderPainted(true); // 原来是 false
//        btn.setFocusPainted(false);
//
//         //设置明显的颜色边框
//        btn.setBackground(new Color(0, 128, 255, 180)); // 半透明蓝色
//        btn.setForeground(Color.WHITE);
//
//        btn.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));

        // 1. 增大按钮尺寸的核心设置
        Font buttonFont = new Font("微软雅黑", Font.BOLD, 32); // 增大字体
        btn.setFont(buttonFont);

        // 2. 设置内边距（增加按钮大小）
        Insets insets = new Insets(10, 10, 10, 10); // 上、左、下、右
        btn.setMargin(insets);

        btn.setPreferredSize(new Dimension(180, 180));
        return btn;
    }
}
