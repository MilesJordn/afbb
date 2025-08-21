package com.example.demo.dto;

public class LoginResponse {
    private String username;
    private String token;
    private String refreshToken;

    public LoginResponse(String username, String token, String refreshToken) {
        this.username = username;
        this.token = token;
        this.refreshToken = refreshToken;
    }

    public String getUsername() {
        return username;
    }

    public String getToken() {
        return token;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}
