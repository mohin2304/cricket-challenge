package com.mohin.cricketpredict.dto;

// One row of the leaderboard: rank, who, and their total points
public class LeaderboardEntry {

    private int rank;              // 1, 1, 3...
    private String username;           // tester1...

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    private int points;              // their total points

}