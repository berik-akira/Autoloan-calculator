package com.example.autoloan.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false,unique = true,length = 255)
    private String username;
    @Column(nullable = false,length = 255)
    private String passwordHash;
    @Column(nullable = false,length = 255)
    private String role;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected User() {


    }

    public User (String username, String passwordHash, String role) {

        this.username= username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
