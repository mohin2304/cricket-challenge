package com.mohin.cricketpredict.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// One user = one row in the users table
@Entity
@Table(name = "users")
public class User {

    // primary key, MySQL gives the number itself (AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    // only the BCrypt hash is saved, never the real password
    // column in MySQL is password_hash, in Java I use passwordHash
    @Column(name = "password_hash")
    private String passwordHash;

    // JPA needs an empty constructor to make a User from a row
    public User() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
