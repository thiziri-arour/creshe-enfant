package com.demo.springJwt.model;

public class AuthenticationResponse {
    private String token;
    private String message;
    private String username;
    private String role;

    public AuthenticationResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }

    public AuthenticationResponse(String token, String message, String username, String role) {
        this(token, message);
        this.username = username;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public String getMessage() {
        return message;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}
