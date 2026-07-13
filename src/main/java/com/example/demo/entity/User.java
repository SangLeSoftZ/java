package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password; // BCrypt hash

    @Column
    private String email;

    @Column(nullable = false)
    private String role; // "ADMIN", "USER", "MANAGER"

    @Column(nullable = false)
    private Boolean active = true;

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
    public void    setUsername(String v) { this.username = v; }

    public String  getPassword() { return password; }
    public void    setPassword(String v) { this.password = v; }

    public String  getEmail()    { return email; }
    public void    setEmail(String v) { this.email = v; }

    public String  getRole()     { return role; }
    public void    setRole(String v) { this.role = v; }

    public Boolean getActive()   { return active; }
    public void    setActive(Boolean v) { this.active = v; }
}
