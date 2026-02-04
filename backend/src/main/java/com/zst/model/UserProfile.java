package com.zst.model;

import jakarta.persistence.*;

// Fix: Don't use @SecondaryTable mapping from User.java anymore if we want independent update.
// Actually, earlier mapping in User.java used @SecondaryTable for UserProfile fields like displayName.
// Ideally, we should separate them or use the User entity to update profile.
// But to match the new repository I just created, let's create a separate Entity.
// However, User.java ALSO maps to "user_profile" via SecondaryTable.
// This will cause conflict if both try to manage the same table.
// Strategy: I will keep UserProfile as a lightweight entity for the specific "user_profile" table.
// And I will tell User.java to be read-only on those fields or just ignore it for now.
// Wait, if I use UserProfileRepository, I am treating user_profile as a main entity.

@Entity
@Table(name = "user_profile")
public class UserProfile {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "real_name")
    private String realName;

    private String major;
    private Integer year;
    private String school;
    
    // JSON type in MySQL, need converter or string. Using String for now.
    private String skills; 
    
    @Column(columnDefinition = "TEXT")
    private String bio;

    private String avatar;

    
    @Column(name = "projects_count")
    private Integer projectsCount;

    @Column(name = "peer_score")
    private Double peerScore;
    
    // Constructors
    public UserProfile() {}
    public UserProfile(Long userId) { this.userId = userId; }

    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getSchool() { return school; }
    public void setSchool(String school) { this.school = school; }

    public String getSkills() { return skills; }
    public void setSkills(String skills) { this.skills = skills; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public Integer getProjectsCount() { return projectsCount; }
    public void setProjectsCount(Integer projectsCount) { this.projectsCount = projectsCount; }
    public Double getPeerScore() { return peerScore; }
    public void setPeerScore(Double peerScore) { this.peerScore = peerScore; }
}
