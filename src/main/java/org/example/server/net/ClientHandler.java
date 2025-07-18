package org.example.server.net;

import com.google.gson.Gson;
import org.example.common.constant.CardType;
import org.example.common.model.CardTypeEvaluator;
import org.example.common.model.GameMessage;
import org.example.common.constant.KeyType;
import org.example.common.constant.MessageType;
import org.example.common.model.PokerCard;
import org.example.common.model.User;
import org.example.server.controller.GameService;
import org.example.server.controller.OnlineUserManager;
import org.example.server.controller.RoomService;
import org.example.server.model.OnlineUser;
import org.example.server.model.PanelMessage;
import org.example.server.model.Player;
import org.example.server.model.Room;

import java.io.*;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.*;

//处理客户端连接
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final GameService gameService = new GameService();
    private final RoomService roomService = new RoomService();
    private final Gson gson = new Gson();

    private BufferedReader in;
    private PrintWriter out;

    // 假设 socketSender 是管理所有 ClientHandler 的工具，负责广播消息
    private final SocketSender socketSender;

    private String currentUsername; // 当前用户用户名，方便使用

    public ClientHandler(Socket socket, SocketSender socketSender) {
        this.socket = socket;
        this.socketSender = socketSender;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("[Request] " + line);
                GameMessage request = GameMessage.fromJson(line);

                GameMessage response = handle(request);

                if (response != null) {
                    send(response);
                }
            }
        } catch (Exception e) {
            System.err.println("[ClientHandler] 连接处理异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (currentUsername != null) {
                    OnlineUserManager.removeUser(currentUsername);
                    SocketSender.getInstance().unregisterUser(currentUsername);
                    System.out.println("用户 " + currentUsername + " 已从 SocketSender 注销");
                }
                socket.close();
                System.out.println("[ClientHandler] Client disconnected: " + socket.getInetAddress());
            } catch (IOException e) {
                System.err.println("[ClientHandler] Error closing socket: " + e.getMessage());
            }
        }
    }

    private GameMessage handle(GameMessage request) {
        if (request == null) {
            return createErrorResponse("Null request received");
        }
        String type = request.getType();
        System.out.println("[Handle] Processing: " + type);
        GameMessage response = null;
        PanelMessage panelMessage = null;

        switch (type) {
            case "HELLO" -> {
                response = new GameMessage("HELLO_ACK");
                response.put(KeyType.STATUS, "SUCCESS");
                response.put(KeyType.PANELMESSAGE, "欢迎连接服务器！");
            }

            case MessageType.LOGIN -> {
                String username = request.getString(KeyType.USERNAME);
                String password = request.getString(KeyType.PASSWORD);
                // 这里假设 login 返回一个 PanelMessage，内含登录结果和数据
                var panelMessage1 = gameService.login(username, password);
                response = new GameMessage(MessageType.LOGIN_RESULT);
                response.put(KeyType.STATUS, panelMessage1.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage1.getMessage());

                if ("SUCCESS".equals(panelMessage1.getStatus())) {
                    this.currentUsername = username; // 记录当前用户名
                    //完成socketSender注册
                    SocketSender.getInstance().registerUser(username, this);
                    String ip = socket.getInetAddress().getHostAddress();
                    OnlineUserManager.addUser(new OnlineUser(username, ip, LocalDateTime.now()));
                    System.out.println("用户 " + username + " 注册到 SocketSender 成功");
                }

                for (Map.Entry<String, Object> entry : panelMessage1.getData().entrySet()) {
                    response.put(entry.getKey(), entry.getValue());
                }
            }

            case MessageType.REGISTER -> {
                panelMessage = gameService.register(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD), request.getString(KeyType.EMAIL));

                response = new GameMessage(MessageType.REGISTER_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
            }

            case MessageType.BACKUP -> {
                System.out.println(request);
                panelMessage = gameService.back_up(request.getString(KeyType.USERNAME));
                response = new GameMessage(MessageType.BACKUP_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());

                OnlineUserManager.removeUser(currentUsername);
                SocketSender.getInstance().unregisterUser(currentUsername);
            }

            case MessageType.SEND_EMAIL -> {
                panelMessage = gameService.changePassword_sendEmail(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD));

                response = new GameMessage(MessageType.SEND_EMAIL_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
            }

            case MessageType.CHANGE_PASSWORD -> {
                panelMessage = gameService.resetPassword(request.getString(KeyType.USERNAME), request.getString(KeyType.PASSWORD), request.getString(KeyType.CODE));
                response = new GameMessage(MessageType.CHANGE_PASSWORD_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
            }

            case MessageType.PURCHASE_AMIYA -> {
                panelMessage = gameService.purchase(request.getString(KeyType.PURCHASE_TYPE), request.getString(KeyType.USERNAME));
                response = new GameMessage(MessageType.PURCHASE_AMITA_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                if (panelMessage.getStatus().equals("SUCCESS")) {
                    response.put(KeyType.AMIYA, true);
                }
            }
            case MessageType.PURCHASE_W -> {
                panelMessage = gameService.purchase(request.getString(KeyType.PURCHASE_TYPE), request.getString(KeyType.USERNAME));
                response = new GameMessage(MessageType.PURCHASE_W_RESULT);
                response.put(KeyType.STATUS, panelMessage.getStatus());
                response.put(KeyType.PANELMESSAGE, panelMessage.getMessage());
                if (panelMessage.getStatus().equals("SUCCESS")) {
                    response.put(KeyType.W, true);
                }
            }

            case MessageType.CREAT_ROOM -> {
                String username = request.getString(KeyType.USERNAME);
                Room room = roomService.createRoom(username);

                response = new GameMessage(MessageType.ROOM_CREATED);
                if (room != null) {
                    response.put(KeyType.STATUS, "SUCCESS");
                    response.put(KeyType.ROOM_ID, room.getRoomId());
                    response.put(KeyType.PLAYERS,
                            room.getPlayers().stream()
                                    .map(p -> Map.of("username", p.getUsername()))
                                    .toList());
                } else {
                    response.put(KeyType.STATUS, "FAIL");
                    response.put(KeyType.PANELMESSAGE, "房间创建失败，请稍后重试");
                }
            }

            case MessageType.JOIN_ROOM -> {
                String roomId = request.getString(KeyType.ROOM_ID);
                String username = request.getString(KeyType.USERNAME);

                boolean success = roomService.joinRoom(roomId, username);

                if (success) {
                    Room room = roomService.getRoom(roomId);
                    response = new GameMessage(MessageType.JOIN_ROOM_RESULT);
                    response.put(KeyType.STATUS, "SUCCESS");
                    response.put(KeyType.PANELMESSAGE, "加入房间成功！");
                    response.put(KeyType.ROOM_ID, roomId);
                    response.put(KeyType.PLAYERS,
                            room.getPlayers().stream()
                                    .map(p -> Map.of("username", p.getUsername()))
                                    .toList());

                    // 通知房间内除自己外其他玩家更新玩家列表
                    GameMessage notifyMessage = new GameMessage(MessageType.PLAYER_JOINED);
                    System.out.println("[ClientHandler] Joined room(转发信息）: " + roomId);
                    notifyMessage.put(KeyType.PLAYERS, roomService.getPlayerListMap(roomId));
                    notifyMessage.put(KeyType.USERNAME, username);
                    SocketSender.getInstance().broadcastToRoomExcept(roomId, username, roomService, notifyMessage);
                } else {
                    response = new GameMessage(MessageType.JOIN_ROOM_RESULT);
                    response.put(KeyType.STATUS, "FAIL");
                    response.put(KeyType.PANELMESSAGE, "加入房间失败（可能已满或不存在）");
                }
            }

            case MessageType.EXIT_ROOM -> {
                String username = request.getString(KeyType.USERNAME);
                String roomId = request.getString(KeyType.ROOM_ID);

                boolean isHost = roomService.isHost(roomId, username);
                Room room = roomService.getRoom(roomId);

                if (isHost) {
                    // 通知所有玩家房间解散
                    for (Player player : room.getPlayers()) {
                        GameMessage notifyMsg = new GameMessage(MessageType.ROOM_DISMISSED);
                        notifyMsg.put(KeyType.PANELMESSAGE, "房主已退出，房间已解散！");
                        SocketSender.getInstance().sendToUser(player.getUsername(), notifyMsg);
                    }
                    roomService.removeRoom(roomId);
                } else {
                    roomService.removePlayer(roomId, username);

                    //通知其他玩家更新列表
                    GameMessage updateMsg = new GameMessage(MessageType.PLAYER_LEFT);
                    updateMsg.put(KeyType.ROOM_ID, roomId);
                    updateMsg.put(KeyType.PLAYERS, roomService.getPlayerListMap(roomId));
                    updateMsg.put(KeyType.USERNAME, username);
                    SocketSender.getInstance().broadcastToRoom(roomId, roomService, updateMsg);
                }

                response = new GameMessage(MessageType.EXIT_ROOM_RESULT);
                response.put(KeyType.STATUS, "SUCCESS");
                response.put(KeyType.PANELMESSAGE, "房主已退出，房间已解散！");
            }

            case MessageType.START_GAME_CHOSE -> {
                String username = request.getString(KeyType.USERNAME);
                String roomId = request.getString(KeyType.ROOM_ID);

                Room room = roomService.getRoom(roomId);
                response = new GameMessage(MessageType.START_GAME_CHOSE_RESULT);
                response.put(KeyType.ROOM_ID, roomId);

                if (room == null) {
                    response.put(KeyType.STATUS, "FAIL");
                    response.put(KeyType.PANELMESSAGE, "房间不存在！");
                    SocketSender.getInstance().sendToUser(username, response);
                    break;
                }

                if (!roomService.isHost(roomId, username)) {
                    response.put(KeyType.STATUS, "FAIL");
                    response.put(KeyType.PANELMESSAGE, "请等待房主开始游戏！");
                    SocketSender.getInstance().sendToUser(username, response);
                    break;
                }

                if (room.getPlayers().size() < 3) {
                    response.put(KeyType.STATUS, "FAIL");
                    response.put(KeyType.PANELMESSAGE, "房间人数不足，至少3人才能开始游戏！");
                    SocketSender.getInstance().sendToUser(username, response);
                    break;
                }

                // 满3人，开始游戏，通知所有人
                GameMessage startMsg = new GameMessage(MessageType.CHOSE_ROLE_PANEL);
                startMsg.put(KeyType.PANELMESSAGE, "游戏开始，请选择角色");
                startMsg.put(KeyType.ROOM_ID, roomId);

                SocketSender.getInstance().broadcastToRoom(roomId, roomService, startMsg);
            }

            case MessageType.READY_GAME -> {
                String username = request.getString(KeyType.USERNAME);
                String roomId = request.getString(KeyType.ROOM_ID);
                String role_name = request.getString(KeyType.ROLENAME);
                Room room = roomService.getRoom(roomId);

                //标记该用户已准备，并记录角色
                roomService.setUserReady(roomId, username, role_name);

                //如果所有人都准备好了
                if (roomService.isAllReady(roomId)) {
                    System.out.println("所有人都准备好了" + roomService.isAllReady(roomId));
                    //发牌
                    Map<String, List<PokerCard>> playerCards = roomService.dealCards(roomId);
                    // 保存每个玩家手牌到 Room
                    for (Map.Entry<String, List<PokerCard>> entry : playerCards.entrySet()) {
                        room.setPlayerCards(entry.getKey(), entry.getValue());
                    }

                    //给所有人发进入游戏页面消息
                    List<Map<String, Object>> players = roomService.getAllPlayersUser(roomId);
                    List<String> playerNames = roomService.getAllPlayersUsernames(roomId);
                    for (String playerName : playerNames) {
                        List<String> orderedNames = roomService.getOrderedPlayers(roomId, playerName); // 排序好 [self, 下家, 上家]

                        GameMessage startGame = new GameMessage(MessageType.START_DDZ_GAME);
                        startGame.put(KeyType.PLAYERS, players);
                        startGame.put(KeyType.PLAYER_NAMES, orderedNames);//按顺序排好队的名字
                        startGame.put(KeyType.ROOM_ID, roomId);
                        startGame.put(KeyType.SELF_USERNAME, username);//表明自己名字
                        //添加玩家手牌
                        startGame.put(KeyType.HAND_CARDS, playerCards.get(playerName));

                        System.out.println("发送START_DDZ_GAME给：" + playerName);
                        socketSender.sendToUser(playerName, startGame);
                    }
                    //启动抢地主流程
                    room = roomService.getRoom(roomId);
                    String firstPlayer = room.getHostUsername();

                    //通知房主开始抢地主
                    GameMessage landlordMsg = new GameMessage(MessageType.CALL_LANDLORD);
                    landlordMsg.put(KeyType.ROOM_ID, roomId);
                    landlordMsg.put(KeyType.CURRENT_PLAYER, firstPlayer);
                    socketSender.sendToUser(firstPlayer, landlordMsg);

                    // 通知其他玩家等待
                    GameMessage waitMsg = new GameMessage(MessageType.WAIT_FOR_LANDLORD);
                    waitMsg.put(KeyType.CURRENT_PLAYER, firstPlayer);
                    socketSender.broadcastToRoomExcept(roomId, firstPlayer, roomService, waitMsg);
                }
            }

            case MessageType.CANCEL_READY -> {
                String username = request.getString(KeyType.USERNAME);
                String roomId = request.getString(KeyType.ROOM_ID);
                String role_name = request.getString(KeyType.ROLENAME);

                //标记该用户未准备
                roomService.cancelUserReady(roomId, username, role_name);
            }

            case MessageType.CHOOSE_LANDLORD -> {
                String roomId = request.getString(KeyType.ROOM_ID);
                String username = request.getString(KeyType.USERNAME);
                boolean grab = request.getBoolean("grab");

                Room room = roomService.getRoom(roomId);
                room.resetPassCount(); // 重置PASS计数
                room.setNewRound(true); // 设置为新回合

                //处理选择
                if (grab) {
                    //确定地主
                    room.setLandlord(username);

                    //给地主添加底牌
                    List<PokerCard> bottomCards = room.getBottomCards();
                    List<PokerCard> landlordCards = room.getPlayerCards(username);
                    landlordCards.addAll(bottomCards);
                    // 重新排序地主牌
                    Collections.sort(landlordCards, (c1, c2) -> {
                        //点数排序
                        int rankCompare = Integer.compare(c1.getRank(), c2.getRank());
                        if (rankCompare != 0) {
                            return rankCompare;
                        }

                        //点数相同的按花色排序
                        String[] suitOrder = {"Club", "Diamond", "Heart", "Spade"};
                        int suit1Index = indexOf(suitOrder, c1.getSuit());
                        int suit2Index = indexOf(suitOrder, c2.getSuit());
                        return Integer.compare(suit1Index, suit2Index);
                    });
                    // 通知所有玩家地主结果
                    GameMessage resultMsg = new GameMessage(MessageType.CALL_LANDLORD_RESULT);
                    resultMsg.put(KeyType.LANDLORD, username);
                    resultMsg.put(KeyType.BOTTOM_CARD, bottomCards);
                    socketSender.broadcastToRoom(roomId, roomService, resultMsg);
                } else {
                    // 轮到下一个玩家
                    List<Player> players = room.getPlayers();
                    int currentIndex = -1;
                    for (int i = 0; i < players.size(); i++) {
                        if (players.get(i).getUsername().equals(username)) {
                            currentIndex = i;
                            break;
                        }
                    }

                    int nextIndex = (currentIndex + 1) % players.size();
                    String nextPlayer = players.get(nextIndex).getUsername();

                    // 通知下一个玩家
                    GameMessage nextMsg = new GameMessage(MessageType.CALL_LANDLORD);
                    nextMsg.put(KeyType.ROOM_ID, roomId);
                    nextMsg.put(KeyType.CURRENT_PLAYER, nextPlayer);
                    socketSender.sendToUser(nextPlayer, nextMsg);

                    // 通知其他玩家等待
                    GameMessage waitMsg = new GameMessage(MessageType.WAIT_FOR_LANDLORD);
                    waitMsg.put(KeyType.CURRENT_PLAYER, nextPlayer);
                    socketSender.broadcastToRoomExcept(roomId, nextPlayer, roomService, waitMsg);
                }
            }

            case MessageType.PLAY_CARDS -> {
                String roomId = request.getString(KeyType.ROOM_ID);
                String username = request.getString(KeyType.USERNAME);
                List<PokerCard> selected_cards = request.getHandCardsList(KeyType.SELECTED_CARD);

                // 获取房间和玩家
                Room room = roomService.getRoom(roomId);
                if (room == null) {
                    GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                    errorMsg.put(KeyType.PANELMESSAGE, "房间不存在");
                    socketSender.sendToUser(username, errorMsg);
                    break;
                }
                Player player = room.getPlayer(username);
                if (player == null) {
                    GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                    errorMsg.put(KeyType.PANELMESSAGE, "玩家不存在");
                    socketSender.sendToUser(username, errorMsg);
                    break;
                }

                // 验证轮次
                if (room.getCurrentPlayer() != null && !room.getCurrentPlayer().isEmpty() && !room.getCurrentPlayer().equals(username)) {
                    GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                    errorMsg.put(KeyType.PANELMESSAGE, "还没轮到你出牌");
                    socketSender.sendToUser(username, errorMsg);
                    break;
                }

                // 验证牌型
                if (selected_cards == null || selected_cards.isEmpty()) {
                    GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                    errorMsg.put(KeyType.PANELMESSAGE, "请选择要出的牌");
                    socketSender.sendToUser(username, errorMsg);
                    break;
                }

                CardType cardType = CardTypeEvaluator.evaluate(selected_cards);
                if (cardType == CardType.INVALID) {
                    GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                    errorMsg.put(KeyType.PANELMESSAGE, "牌型不合法");
                    socketSender.sendToUser(username, errorMsg);
                    break;
                }

                // 验证是否能压过上家
                List<PokerCard> lastPlayed = room.getLastPlayedCards();
                if (!room.isNewRound() && lastPlayed != null && !lastPlayed.isEmpty()) {
                    if (!CardTypeEvaluator.canBeat(room.getLastPlayedCards(), selected_cards)) {
                        GameMessage errorMsg = new GameMessage(MessageType.ERROR);
                        errorMsg.put(KeyType.PANELMESSAGE, "牌太小！");
                        socketSender.sendToUser(username, errorMsg);
                        break;
                    }
                }

                //如果出牌合理，所有的人在前端在game panel的center play area都显示出的牌
                // 从玩家手牌中移除已出的牌（服务端同步）
                room.playCards(username, selected_cards);
                // 更新游戏状态
                room.setLastCardType(CardTypeEvaluator.evaluate(selected_cards));
                room.setLastPlayedCards(selected_cards);
                room.setLastPlayer(username);
                room.setNewRound(false);

                // 重置PASS计数
                room.resetPassCount();

                // 确定下一个玩家
                String nextPlayer = roomService.getNextPlayerUsername(room, username);
                room.setCurrentPlayer(nextPlayer);

                // 广播出牌事件
                GameMessage broadcastMsg = new GameMessage(MessageType.PLAY_CARDS_BROADCAST);
                broadcastMsg.put(KeyType.USERNAME, username);// 谁出的牌
                broadcastMsg.put(KeyType.SELECTED_CARD, selected_cards); // 出的哪些牌
                broadcastMsg.put(KeyType.NEXT_PLAYER, nextPlayer);// 谁是下一个出牌的人
                broadcastMsg.put(KeyType.IS_NEW_ROUND, false); // 因为有人出牌了
                socketSender.broadcastToRoom(roomId, roomService, broadcastMsg);

                // 检查游戏是否结束
                List<PokerCard> cards = room.getPlayerCards(username);
                System.out.println(username + "还剩" + cards.size() + "张牌；" + cards);
                if (cards.size() == 0) {
                    GameMessage gameOverMsg = new GameMessage(MessageType.GAME_OVER);
                    gameOverMsg.put(KeyType.WINNER, username);
                    gameOverMsg.put(KeyType.ROOM_ID, roomId);
                    gameOverMsg.put(KeyType.LANDLORD, room.getLandlordName());

                    Map<String, String> roles = room.getPlayerRoles();
                    for (Map.Entry<String, String> entry : roles.entrySet()) {
                        gameOverMsg.put("ROLE_" + entry.getKey(), entry.getValue());
                    }

                    gameService.updateAfterGame(username, room);
                    socketSender.broadcastToRoom(roomId, roomService, gameOverMsg);
                }

                    return null; // 结束当前处理流程
            }
                case MessageType.PASS -> {
                    String roomId = request.getString(KeyType.ROOM_ID);
                    String username = request.getString(KeyType.USERNAME);
                    List<PokerCard> lastPlayed = request.getHandCardsList(KeyType.LAST_CARDS);
                    String passUsername = request.getString(KeyType.LAST_USER);

                    Room room = roomService.getRoom(roomId);
                    if (room == null) break;

                    // 更新PASS计数
                    room.incrementPassCount();

                    // 检查是否需要开始新回合
                    boolean isNewRound = room.shouldStartNewRound();
                    if (isNewRound) {
                        room.resetPassCount(); // 重置计数器
                        room.setNewRound(true);
                        room.setLastPlayedCards(null); // 清空上一轮出的牌
                    }

                    // 轮到下一个人出牌
                    String nextPlayer = roomService.getNextPlayerUsername(room, username);
                    room.setCurrentPlayer(nextPlayer);

                    // 通知所有房间内玩家
                    GameMessage broadcastMsg = new GameMessage(MessageType.PASS_RESULT);
                    broadcastMsg.put(KeyType.USERNAME, username);// 谁pass
                    broadcastMsg.put(KeyType.NEXT_PLAYER, nextPlayer);// 谁是下一个出牌的人
                    broadcastMsg.put(KeyType.IS_NEW_ROUND, isNewRound);
                    socketSender.broadcastToRoom(roomId, roomService, broadcastMsg);
                }

            case MessageType.REQUEST_RANKING -> {
                String username = request.getString(KeyType.USERNAME);

                // 获取排行榜数据（调用 GameService）
                List<User> coinList = gameService.getTopUsersByCoin(30); // 取前10名
                List<User> winList = gameService.getTopUsersByWinCount(30);

                // 返回结果
                response = new GameMessage(MessageType.RANKING_RESULT);
                response.put("RANK_COIN_LIST", coinList);
                response.put("RANK_WIN_LIST", winList);
                //sendMessage(response);
            }

                default -> {
                    response = createErrorResponse("未知请求类型：" + type);
                }
            }

            return response;
        }

        private GameMessage createErrorResponse (String errorMessage){
            GameMessage response = new GameMessage(MessageType.ERROR);
            response.put(KeyType.STATUS, "ERROR");
            response.put(KeyType.PANELMESSAGE, errorMessage);
            return response;
        }
        // 辅助方法：获取元素在数组中的索引
        private int indexOf (String[]array, String value){
            for (int i = 0; i < array.length; i++) {
                if (array[i].equals(value)) return i;
            }
            return -1;
        }

        // 发送消息给客户端
        public synchronized void send (GameMessage msg){
            try {
                String json = msg.toJson();
                out.println(json);
                out.flush();
            } catch (Exception e) {
                System.err.println("[ClientHandler] 发送消息异常: " + e.getMessage());
                e.printStackTrace();
            }
        }

        //TODO 游戏结束
        private void handleGameOver (Room room, String winner){
//        // 计算积分
//        Map<String, Integer> scores = roomService.calculateScores(room, winner);
//
//        // 广播游戏结束
//        GameMessage gameOverMsg = new GameMessage(MessageType.GAME_OVER);
//        gameOverMsg.put("winner", winner);
//        gameOverMsg.put("scores", scores);
//        socketSender.broadcast(room.getId(), gameOverMsg);
//
//        // 更新数据库
//        roomService.updatePlayerScores(scores);
//        }
}
}