package com.example.demo.jwt.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Username không được để trống")
    @Size(min = 3, max = 50, message = "Username phải từ 3 đến 50 ký tự")
    private String username;

    @NotBlank(message = "Password không được để trống")
    @Size(min = 6, message = "Password phải ít nhất 6 ký tự")
    private String password;

    @Email(message = "Email không đúng định dạng")
    private String email;

    public String getUsername() { return username; }
    public void   setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void   setPassword(String password) { this.password = password; }

    public String getEmail()    { return email; }
    public void   setEmail(String email) { this.email = email; }
}
