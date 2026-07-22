package com.example.demo.dto;

// Tuần 2: thêm refreshToken bên cạnh accessToken
public class LoginResponse {

    private Long    id;
    private String  username;
    private String  email;
    private String  role;
    private Boolean active;

    // Tuần 1: token (giữ lại để Flutter không bị break)
    private String  token;

    // Tuần 2: tách rõ accessToken + refreshToken
    private String  accessToken;
    private String  refreshToken;

    public LoginResponse(Long id, String username, String email,
                         String role, Boolean active,
                         String accessToken, String refreshToken) {
        this.id           = id;
        this.username     = username;
        this.email        = email;
        this.role         = role;
        this.active       = active;
        this.accessToken  = accessToken;
        this.refreshToken = refreshToken;
        this.token        = accessToken; // giữ backward compat với Flutter tuần 1
    }

    public Long    getId()           { return id; }
    public String  getUsername()     { return username; }
    public String  getEmail()        { return email != null ? email : ""; }
    public String  getRole()         { return role; }
    public Boolean getActive()       { return active; }
    public String  getToken()        { return token; }        // tuần 1 compat
    public String  getAccessToken()  { return accessToken; }
    public String  getRefreshToken() { return refreshToken; }
}
