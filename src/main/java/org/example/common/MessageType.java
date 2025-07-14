package org.example.common;

public class MessageType {
    //客户端
    public static final String LOGIN = "LOGIN";
    public static final String REGISTER = "REGISTER";
    public static final String CHANGE_PASSWORD = "CHANGE_PASSWORD";
    public static final String SEND_EMAIL = "SEND_EMAIL";
    public static final String BACKUP = "BACKUP";
    public static final String PURCHASE = "PURCHASE";

    //服务器端
    public static final String LOGIN_RESULT = "LOGIN_RESULT";
    public static final String REGISTER_RESULT = "REGISTER_RESULT";
    public static final String CHANGE_PASSWORD_RESULT = "CHANGE_PASSWORD_RESULT";
    public static final String SEND_EMAIL_RESULT = "SEND_EMAIL_RESULT";
    public static final String BACKUP_RESULT = "BACKUP_RESULT";
    public static final String ERROR = "ERROR";
    public static final String PURCHASE_RESULT = "PURCHASE_RESULT";
}
