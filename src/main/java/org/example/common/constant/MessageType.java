package org.example.common.constant;

public class MessageType {
    //客户端
    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String CHANGE_PASSWORD = "CHANGE_PASSWORD";
    public static final String SEND_EMAIL = "SEND_EMAIL";
    public static final String BACKUP = "BACKUP";
    //public static final String PURCHASE = "PURCHASE";
    public static final String CREAT_ROOM = "CREAT_ROOM";

    public static final String EXIT_ROOM = "EXIT_ROOM";
    public static final String JOIN_ROOM = "JOIN_ROOM";
    public static final String PURCHASE_AMIYA = "PURCHASE_AMIYA";
    public static final String PURCHASE_W = "PURCHASE_W";
    public static final String CANCEL_READY = "CANCEL_READY";
    public static final String READY_GAME = "READY_GAME";
    public static final String PLAY_CARDS =  "PLAY_CARDS";
    public static final String PASS = "PASS";
    public static final String START_GAME_CHOSE = "START_GAME_CHOSE";//游戏开始选择角色


    //服务器端
    public static final String LOGIN_RESULT = "LOGIN_RESULT";
    public static final String REGISTER_RESULT = "REGISTER_RESULT";
    public static final String CHANGE_PASSWORD_RESULT = "CHANGE_PASSWORD_RESULT";
    public static final String SEND_EMAIL_RESULT = "SEND_EMAIL_RESULT";
    public static final String BACKUP_RESULT = "BACKUP_RESULT";
    public static final String ERROR = "ERROR";
    public static final String PURCHASE_AMITA_RESULT = "PURCHASE_AMIYA_RESULT";
    public static final String PURCHASE_W_RESULT = "PURCHASE_W_RESULT";
    public static final String ROOM_CREATED = "ROOM_CREATED";
    public static final String PLAYER_JOINED = "PLAYER_JOINED"; // 推送新玩家加入
    public static final String PLAYER_LEFT = "PLAYER_LEFT";//推送玩家离开


    public static final String JOIN_ROOM_RESULT = "JOIN_ROOM_RESULT";
    public static final String ROOM_DISMISSED = "ROOM_DISMISSED";
    public static final String EXIT_ROOM_RESULT = "EXIT_ROOM_RESULT";
    public static final String START_GAME_CHOSE_RESULT = "START_GAME_CHOSE_RESULT";//返回选择角色
    public static final String START_GAME_RESULT = "START_GAME_RESULT";
    public static final String GAME_STARTED = "GAME_STARTED";

    public static final String DEAL_CARDS = "DEAL_CARDS";//发手牌
    public static final String CALL_LANDLORD = "CALL_LANDLORD";//通知叫地主
    public static final String SHOW_LANDLORD = "SHOW_LANDLORD";//显示谁是地主
    public static final String YOUR_TURN = "YOUR_TURN";//通知出牌
    public static final String PLAY_RESULT= "PLAY_RESULT";//出牌成功/失败
    public static final String GAME_OVER = "GAME_OVER";
    public static final String CALL_LANDLORD_RESULT = "CALL_LANDLORD_RESULT";


    public static final String CHOSE_ROLE_PANEL = "CHOSE_ROLE_PANEL";
    public static final String CHOSE_ROLE_PANEL_RESULT = "CHOSE_ROLE_PANEL_RESULT";
    public static final String START_DDZ_GAME = "START_DDZ_GAME";
    public static final String WAIT_FOR_LANDLORD = "WAIT_FOR_LANDLORD";
    public static final String CHOOSE_LANDLORD = "CHOOSE_LANDLORD";
    public static final String PLAY_CARDS_BROADCAST = "PLAY_CARDS_BROADCAST";
    public static final String PASS_RESULT = "PASS_RESULT";
    public static final String REQUEST_RANKING = "REQUEST_RANKING";
    public static final String RANKING_RESULT = "RANKING_RESULT";
}
