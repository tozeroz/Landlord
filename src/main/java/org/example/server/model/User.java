package org.example.server.model;

public class User {
    private int id;
    private String userId;
    private String username;
    private String password;
    private String email;
    private int money;
    private int totalScore;
    private int winCount;
    private boolean online;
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
//        this.totalScore = 0;
//        this.winCount = 0;
//        this.online = false;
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
    public void setTotalScore(int totalScore){
        this.totalScore = totalScore;
    }
    public void setOnline(boolean online){
        this.online = online;
    }
    public void setId(int id){
        this.id = id;
    }
    public void setUserId(String id){
        this.userId = id;
    }
    public void addWinCount(int winCount){
        this.winCount += winCount;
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
        return this.totalScore;
    }
    public int getWinCount(){
        return this.winCount;
    }
    public boolean getOnline(){
        return this.online;
    }


}
