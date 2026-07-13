package com.example.demo.jwt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // BCrypt hash — không bao giờ lưu plain text

    @Column
    private String email;

    @Column(nullable = false)
    private String role; // "ADMIN", "USER", "MANAGER"

    @Column(nullable = false)
    private Boolean active = true;

    // ── Constructors ──────────────────────────────────────────────────

    public User() {}

    public User(String username, String password, String email, String role, Boolean active) {
        this.username = username;
        this.password = password;
        this.email    = email;
        this.role     = role;
        this.active   = active;
    }

    // ── Builder ───────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String  username;
        private String  password;
        private String  email;
        private String  role   = "USER";
        private Boolean active = true;

        public Builder username(String v) { this.username = v; return this; }
        public Builder password(String v) { this.password = v; return this; }
        public Builder email(String v)    { this.email    = v; return this; }
        public Builder role(String v)     { this.role     = v; return this; }
        public Builder active(Boolean v)  { this.active   = v; return this; }

        public User build() {
            return new User(username, password, email, role, active);
        }
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public Long    getId()       { return id; }

    public String  getUsername() { return username; }
    public void    setUsername(String username) { this.username = username; }

    public String  getPassword() { return password; }
    public void    setPassword(String password) { this.password = password; }

    public String  getEmail()    { return email; }
    public void    setEmail(String email) { this.email = email; }

    public String  getRole()     { return role; }
    public void    setRole(String role) { this.role = role; }

    public Boolean getActive()   { return active; }
    public void    setActive(Boolean active) { this.active = active; }
}
