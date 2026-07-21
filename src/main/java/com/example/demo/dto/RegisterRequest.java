package com.example.demo.dto;

import com.example.demo.validator.PasswordMatches;
import com.example.demo.validator.ValidPassword;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Tuần 3 — Bài 6+7: Custom Validator Annotation
 *
 * @ValidPassword   → kiểm tra độ mạnh password (cấp field)
 * @PasswordMatches → kiểm tra password == confirmPassword (cấp class)
 */
@PasswordMatches
public class RegisterRequest {

    @NotBlank(message = "Username không được để trống")
    @Size(min = 3, max = 50, message = "Username phải từ 3 đến 50 ký tự")
    private String username;

    @ValidPassword
    private String password;

    @NotBlank(message = "Xác nhận mật khẩu không được để trống")
    private String confirmPassword;

    @Email(message = "Email không đúng định dạng")
    private String email;

    public String getUsername()        { return username; }
    public void   setUsername(String v)        { this.username = v; }

    public String getPassword()        { return password; }
    public void   setPassword(String v)        { this.password = v; }

    public String getConfirmPassword() { return confirmPassword; }
    public void   setConfirmPassword(String v) { this.confirmPassword = v; }

    public String getEmail()           { return email; }
    public void   setEmail(String v)   { this.email = v; }
}
