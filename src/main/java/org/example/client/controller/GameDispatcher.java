package org.example.client.controller;

import org.example.client.gui.*;
import org.example.client.manager.UIManager;
import org.example.common.model.GameMessage;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.constant.PageConstants;
import org.example.common.model.PokerCard;
import org.example.common.model.User;

import java.util.List;
import java.util.Map;

//客户端消息分发中心
public class GameDispatcher {
    private static final GameDispatcher instance = new GameDispatcher();

    public static GameDispatcher getInstance(){
        return instance;
    }
    private GamePanel gamePanel;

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
                    boolean amiya = response.getBoolean(KeyType.AMIYA); // 新加的角色信息
                    boolean w = response.getBoolean(KeyType.W);
                    boolean first_login = response.getBoolean(KeyType.FIRSTLOFIN);

                    User user = new User(userId, username, password, email, money, totalScore, winCount, true, amiya, w, first_login);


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

            case MessageType.PURCHASE_AMITA_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);
                if (status.equals("SUCCESS")) {

                    //更新当前用户信息
                    User user = GameClientFrame.getInstance().getCurrentUser();
                    String userId = user.getUserId();
                    String username= user.getUsername();
                    String password = user.getPassword();
                    String email = user.getEmail();
                    int money = user.getMoney();
                    int totalScore = user.getTotalScore();
                    int winCount = user.getWinCount();
                    boolean online = user.getOnline();
                    boolean amiya = user.getAmiya();
                    boolean w = user.getW();
                    boolean first_login = user.isFirstLogin();
                    User currentUser = new User(userId, username, password, email, money ,totalScore, winCount, online, response.getBoolean(KeyType.AMIYA), w, first_login);
                    GameClientFrame.getInstance().setCurrentUser(currentUser);

                    System.out.println("currentUser:"+ money + "AMIYA:"+ response.getBoolean(KeyType.AMIYA));

                    // 提示 + 刷新角色面板
                    TipDialog.showMessage(GameClientFrame.getInstance(), message);
                    //GameClientFrame.getInstance().refreshSelectRolePanel();

                } else {
                    TipDialog.showMessage(GameClientFrame.getInstance(), message); // 显示失败原因
                }
            }
            case MessageType.PURCHASE_W_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);
                if (status.equals("SUCCESS")) {

                    //更新当前用户信息
                    User user = GameClientFrame.getInstance().getCurrentUser();
                    String userId = user.getUserId();
                    String username= user.getUsername();
                    String password = user.getPassword();
                    String email = user.getEmail();
                    int money = user.getMoney();
                    int totalScore = user.getTotalScore();
                    int winCount = user.getWinCount();
                    boolean online = user.getOnline();
                    boolean amiya = user.getAmiya();
                    boolean w = user.getW();
                    boolean first_login = user.isFirstLogin();
                    User currentUser = new User(userId, username, password, email, money ,totalScore, winCount, online, amiya, response.getBoolean(KeyType.W), first_login);
                    GameClientFrame.getInstance().setCurrentUser(currentUser);

                    // 提示 + 刷新角色面板
                    TipDialog.showMessage(GameClientFrame.getInstance(), message);
                    //GameClientFrame.getInstance().refreshSelectRolePanel();

                } else {
                    TipDialog.showMessage(GameClientFrame.getInstance(), message); // 显示失败原因
                }
            }
            case MessageType.ERROR -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if(status.equals("ERROR")){
                    TipDialog.showMessage(GameClientFrame.getInstance(), message);
                }
            }

            case MessageType.ROOM_CREATED -> {
                String roomId = response.getString(KeyType.ROOM_ID);
                List<Map<String,Object>> players = response.getMapList(KeyType.PLAYERS);

                RoomPanel roomPanel = new RoomPanel(GameClientFrame.getInstance(), roomId);
                roomPanel.updatePlayerList(players);

                GameClientFrame.getInstance().addPage(PageConstants.ROOM, roomPanel);
                GameClientFrame.getInstance().showPage(PageConstants.ROOM);
            }

            case MessageType.JOIN_ROOM_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("SUCCESS".equals(status)) {
                    String roomId = response.getString(KeyType.ROOM_ID);
                    List<Map<String,Object>> playerList = response.getMapList(KeyType.PLAYERS);

                    RoomPanel roomPanel = new RoomPanel(GameClientFrame.getInstance(), roomId);
                    roomPanel.updatePlayerList(playerList);
                    GameClientFrame.getInstance().addPage(PageConstants.ROOM, roomPanel);
                    GameClientFrame.getInstance().showPage(PageConstants.ROOM);
                }

                TipDialog.showMessage(GameClientFrame.getInstance(), message);
            }
            case MessageType.ROOM_DISMISSED -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                TipDialog.showMessage(GameClientFrame.getInstance(),message);
                UIManager.getInstance().showPage(PageConstants.LOBBY);
            }

            case MessageType.PLAYER_LEFT -> {
                List<Map<String, Object>> updatedPlayers = response.getMapList(KeyType.PLAYERS);
                RoomPanel currentPanel = (RoomPanel) GameClientFrame.getInstance().getPage(PageConstants.ROOM);
                currentPanel.updatePlayerList(updatedPlayers);

                String username = response.getString(KeyType.USERNAME);
                TipDialog.showMessage(GameClientFrame.getInstance(), "玩家" + username + "退出房间！");
            }

            case MessageType.EXIT_ROOM_RESULT -> {
                // 可选处理，跳转回 lobby
                TipDialog.showMessage(GameClientFrame.getInstance(), "退出房间成功！");
                UIManager.getInstance().showPage(PageConstants.LOBBY);
            }

            //新玩家加入
            case MessageType.PLAYER_JOINED -> {
                List<Map<String, Object>> updatedPlayers = response.getMapList(KeyType.PLAYERS);
                RoomPanel panel = (RoomPanel) GameClientFrame.getInstance().getPage(PageConstants.ROOM);
                panel.updatePlayerList(updatedPlayers);

                String newUsername = response.getString(KeyType.USERNAME);
                TipDialog.showMessage(GameClientFrame.getInstance(), "玩家" + newUsername + "加入房间！");
                UIManager.getInstance().showPage(PageConstants.ROOM);
            }
            //开始游戏结果
            case MessageType.START_GAME_CHOSE_RESULT -> {
                String status = response.getString(KeyType.STATUS);
                String message = response.getString(KeyType.PANELMESSAGE);

                if ("FAIL".equals(status)) {
                    TipDialog.showMessage(GameClientFrame.getInstance(), message);
                }
            }
            //游戏开始成功，开始选择角色
            case MessageType.CHOSE_ROLE_PANEL -> {
                String message = response.getString(KeyType.PANELMESSAGE);
                String roomId = response.getString(KeyType.ROOM_ID);

                TipDialog.showMessage(GameClientFrame.getInstance(), message);
                GameSelectRolePanel panel = new GameSelectRolePanel(GameClientFrame.getInstance(), roomId);
                GameClientFrame.getInstance().addPage(PageConstants.SELECT_ROLE2, panel);
                GameClientFrame.getInstance().showPage(PageConstants.SELECT_ROLE2); // 切换到选择角色页面
            }

            case MessageType.START_DDZ_GAME -> {
                List<String> playerNames = response.getStringList(KeyType.PLAYER_NAMES);
                List<Map<String, Object>> players = response.getMapList(KeyType.PLAYERS);
                String roomId = response.getString(KeyType.ROOM_ID);
                String self = response.getString(KeyType.SELF_USERNAME);
                List<PokerCard> handcards = response.getHandCardsList(KeyType.HAND_CARDS);

                TipDialog.showMessage(GameClientFrame.getInstance(), "游戏开始");
                gamePanel = new GamePanel(GameClientFrame.getInstance(), players, playerNames, roomId);
                gamePanel.setHandCards(handcards);
                GameClientFrame.getInstance().addPage(PageConstants.GAME, gamePanel);
                GameClientFrame.getInstance().showPage(PageConstants.GAME);
            }
            //处理抢地主
            case MessageType.CALL_LANDLORD -> {
                String currentPlayer = response.getString(KeyType.CURRENT_PLAYER);
                gamePanel.updateLandlordStatus(currentPlayer);

                //如果是当前玩家，显示按钮
                if(currentPlayer.equals(GameClientFrame.getInstance().getCurrentUser().getUsername())) {
                    gamePanel.showLandlordButtons(true);
                }
            }

            //等待其他玩家抢地主
            case MessageType.WAIT_FOR_LANDLORD -> {
                String currentPlayer = response.getString(KeyType.CURRENT_PLAYER);
                gamePanel.updateLandlordStatus(currentPlayer);
            }

            case MessageType.CALL_LANDLORD_RESULT -> {
                String landlord = response.getString(KeyType.LANDLORD);
                List<PokerCard> bottomCards = response.getHandCardsList(KeyType.BOTTOM_CARD);

                //如果是地主，就添加底牌
                if(landlord.equals(GameClientFrame.getInstance().getCurrentUser().getUsername())) {
                    gamePanel.addBottomCards(bottomCards);
                }

                gamePanel.setStatusLabel(landlord + " 成为地主!");
                gamePanel.showLandlordButtons(false);
                gamePanel.showLandlord(landlord);
                gamePanel.showBottomCards(bottomCards);
                //gamePanel.showBottomCardPanel(landLord, bottomCards);
            }
            case MessageType.PLAY_CARDS_BROADCAST -> {
                String player = response.getString(KeyType.USERNAME);
                List<PokerCard> cards = response.getHandCardsList(KeyType.SELECTED_CARD);
                String nextPlayer = response.getString(KeyType.NEXT_PLAYER);
                boolean isNewRound = response.getBoolean(KeyType.IS_NEW_ROUND);

                if (gamePanel != null) {
                    // 更新出牌显示
                    gamePanel.showPlayedCards(player, cards);

                    // 更新牌数
                    int newCount = gamePanel.findPlayerHandCount(player) - cards.size();
                    gamePanel.updatePlayerCardCount(player, newCount);

                    // 更新游戏状态
                    gamePanel.updateLastPlayedCards(cards, player, isNewRound);

                    // 如果是轮到自己
                    if (nextPlayer.equals(GameClientFrame.getInstance().getCurrentUser().getUsername())) {
                        gamePanel.setStatusLabel("轮到你出牌了");
                        gamePanel.showPlayButtons(true);
                    } else {
                        gamePanel.setStatusLabel("等待 " + nextPlayer + " 出牌");
                        gamePanel.showPlayButtons(false);
                    }
                }
            }

            default -> {
                // 其他消息类型处理
            }
        }
    }

}
