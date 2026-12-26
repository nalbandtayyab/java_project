package com.sms.model;

/**
 * Admin account model backed by the admins table.
 */
public class Admin {

    private Integer id;
    private String username;
    private String passwordHash;

    public Admin() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    @Override
    public String toString() {
        // Omit passwordHash so credentials are never leaked in logs.
        return "Admin{id=" + id + ", username='" + username + "'}";
    }
}
