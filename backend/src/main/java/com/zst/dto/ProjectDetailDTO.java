package com.zst.dto;

import com.zst.model.Project;
import java.time.LocalDateTime;

public class ProjectDetailDTO {
    private Long id;
    private Long teamId;
    private String title;
    private String description;
    private String progress;
    private LocalDateTime updatedAt;
    
    // Enhanced fields
    private Long leaderId;
    private Long mentorId;
    private String mentorName;
    private String mentorStatus;
    private Integer memberCount;
    private String teamName;

    public ProjectDetailDTO(Project p) {
        this.id = p.getId();
        this.teamId = p.getTeamId();
        this.title = p.getTitle();
        this.description = p.getDescription();
        // progress is JSON string in entity, pass as is
    }

    // Getters Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getProgress() { return progress; }
    public void setProgress(String progress) { this.progress = progress; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Long getLeaderId() { return leaderId; }
    public void setLeaderId(Long leaderId) { this.leaderId = leaderId; }
    
    public Long getMentorId() { return mentorId; }
    public void setMentorId(Long mentorId) { this.mentorId = mentorId; }

    public String getMentorName() { return mentorName; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }
    public String getMentorStatus() { return mentorStatus; }
    public void setMentorStatus(String mentorStatus) { this.mentorStatus = mentorStatus; }
    public Integer getMemberCount() { return memberCount; }
    public void setMemberCount(Integer memberCount) { this.memberCount = memberCount; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
}
