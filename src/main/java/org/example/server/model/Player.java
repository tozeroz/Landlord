package org.example.server.model;

public class Player {
    private String username;
    private int money;
    private boolean online;
    private int score;
    public Player(String username, int money, int score, boolean online) {
        this.username = username;
        this.money = money;
        this.score = score;
        this.online = online;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public int getMoney() { return money; }
    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public void addScore(int points) { money += points; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
