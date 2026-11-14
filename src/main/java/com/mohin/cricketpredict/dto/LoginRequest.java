package com.mohin.cricketpredict.dto;

// the login sends as JSON: {"username": "...", "password": "..."}
// Spring fills these by matching the names, so they must be the same as the JSON
public class LoginRequest {
    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
