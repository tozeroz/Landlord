package org.example.server.model;

public class Player {
    private String username;
    private String roleName = null;
    private int money;
    private int score;
    private boolean ready = false;
    private boolean isLandlord = false;

    public Player(String username, int money, int score) {
        this.username = username;
        this.money = money;
        this.score = score;
    }

    public Player(String username) {
        this.username = username;
    }


    public boolean isReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public boolean isLandlord() {
        return isLandlord;
    }

    public void setLandlord(boolean landlord) {
        isLandlord = landlord;
    }
    // Getters and Setters
    public String getUsername() { return username; }
    public int getMoney() { return money; }
    public void addScore(int points) { money += points; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public void setRole(String roleName) {
        this.roleName = roleName;
    }
    public String getRole() { return roleName; }
}
