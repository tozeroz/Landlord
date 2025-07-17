package org.example.server.controller;

import org.example.server.model.OnlineUser;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class OnlineUserManager {
    private static final List<OnlineUser> onlineUsers = new CopyOnWriteArrayList<>();

    public static void addUser(OnlineUser user){
        onlineUsers.add(user);
    }

    //遍历列表，移除所有满足条件的元素
    public static void removeUser(String username){
        onlineUsers.removeIf(u -> u.getUsername().equals(username));
    }

    //返回当前在线用户列表的一个副本，防止外部直接修改内部列表
    public static List<OnlineUser> getUsers() {
        return new CopyOnWriteArrayList<>(onlineUsers); // 防止线程冲突
    }
}

