package org.example.common.model;

import com.google.gson.annotations.Expose;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

public class User {
    private String userId;
    private String username;
    private String password;
    private String email;
    private int money;

//    @Expose(serialize = false, deserialize = false)
//    private LocalDateTime create_time;
    private int total_score;
    private int win_count;
    private boolean online;
    private boolean amiya;
    private boolean w;
    private boolean first_login;
    //TODO: 后续加上以购买的东西，或者累计得分或者胜利局数排行

    public User(){}

    public User(String username, String password, String email, int money){
        this.username = username;
        this.password = password;
        this.email = email;
        this.money = money;
    }

    //初始注册账户
    public User(String userId, String username, String password, String email, int money){
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.money = money;
        this.total_score = 0;
        this.win_count = 0;
        this.online = false;
        //this.create_time = LocalDateTime.now();
        this.amiya = false;
        this.w = false;
        this.first_login = true;
    }
    public User(String userId, String username, String password, String email, int money, int total_score, int win_count, boolean online, boolean amiya, boolean w, boolean first_login){
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.money = money;
        this.total_score = total_score;
        this.win_count = win_count;
        this.online = online;
       // this.create_time = LocalDateTime.now();
        this.amiya = amiya;
        this.w = w;
        this.first_login = first_login;
    }


    //getter和setter方法
    public void setUsername(String username){
        this.username = username;
    }
    public void setPassword(String password){
        this.password = password;
    }
    public void setEmail(String email){
        this.email = email;
    }
    public void setMoney(int money){
        this.money = money;
    }
    public void setTotalScore(int total_score){
        this.total_score = total_score;
    }
    public void setOnline(boolean online){
        this.online = online;
    }

    public void setUserId(String id){
        this.userId = id;
    }
    public void setWinCount(int win_count){
        this.win_count = win_count;
    }
//    public void setCreateTime(LocalDateTime create_time){
//        this.create_time = create_time;
//    }
    public void setAmiya(boolean amiya){
        this.amiya = amiya;
    }
    public void setW(boolean w){
        this.w = w;
    }
    public String  getUsername(){
        return this.username;
    }
    public String getUserId(){
        return this.userId;
    }
    public String getPassword(){
        return this.password;
    }
    public String getEmail(){
        return this.email;
    }
    public int getMoney(){
        return this.money;
    }
    public  int getTotalScore(){
        return this.total_score;
    }
    public int getWinCount(){
        return this.win_count;
    }
    public boolean getOnline(){
        return this.online;
    }
    public boolean getAmiya(){
        return this.amiya;
    }
    public boolean getW(){
        return this.w;
    }

    public void addWinCount(int winCount){
        this.win_count += winCount;
    }
    //调试
    public String toString(){
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", money=" + money +
//                ", create_time=" + create_time +
                ", total_score=" + total_score +
                ", win_count=" + win_count +
                ", online=" + online +
                ", amiya=" + amiya +
                ", w=" + w +
                '}';
    }

    public boolean isFirstLogin() {
        return first_login;
    }

    public void setFirstLogin(boolean b) {
        first_login = b;
    }

//    // 返回创建时间
//    public String getCreateTime() {
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
//        return create_time.format(formatter);
//    }
}
