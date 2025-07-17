package org.example.server.model;

import java.time.LocalDateTime;

//添加在线用户
public class OnlineUser {
    private String username;
    private String ip;
    private LocalDateTime connetTime;

    public OnlineUser(String username, String ip, LocalDateTime connetTime){
        this.username = username;
        this.ip = ip;
        this.connetTime = connetTime;
    }
    public String getUsername(){
        return username;
    }
    public String getIp(){
        return ip;
    }
    public LocalDateTime getConnetTime(){
        return connetTime;
    }
}
