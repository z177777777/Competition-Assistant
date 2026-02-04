package com.zst.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;

    @Column(name = "password_hash")
    private String passwordHash;
    
    // @Column(table = "user_profile", name = "display_name")
    @Transient
    private String displayName;
    
    // @Column(table = "user_profile")
    @Transient
    private String major;

    // @Column(table = "user_profile", name = "profile_vector")
    // @Lob
    @Transient
    private byte[] profileVector;
    
    // Added fields to match previous assumption in other files
    private String email;
    private Integer status;
    @Transient
    private String skills;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
