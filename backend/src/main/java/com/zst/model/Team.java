package com.zst.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "competition_id")
    private Long competitionId;

    @Column(nullable = false)
    private String name; // title

    @Column(name = "leader_id")
    private Long leaderId;

    @Column(length = 32)
    private String status; // OPEN, FULL, CLOSED

    @Column(columnDefinition = "json")
    private String metadata; // Stores JSON: { type, maxMembers, currentMembers, neededRoles, description, leaderName, mentor, avatar, competitionName }

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "mentor_id")
    private Long mentorId;

    @Column(name = "mentor_status")
    private String mentorStatus; // NONE, PENDING, APPROVED, REJECTED

    @Column(name = "deletion_requested")
    private Boolean deletionRequested = false;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCompetitionId() { return competitionId; }
    public void setCompetitionId(Long competitionId) { this.competitionId = competitionId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getLeaderId() { return leaderId; }
    public void setLeaderId(Long leaderId) { this.leaderId = leaderId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getMentorId() { return mentorId; }
    public void setMentorId(Long mentorId) { this.mentorId = mentorId; }

    public String getMentorStatus() { return mentorStatus; }
    public void setMentorStatus(String mentorStatus) { this.mentorStatus = mentorStatus; }

    public Boolean getDeletionRequested() { return deletionRequested; }
    public void setDeletionRequested(Boolean deletionRequested) { this.deletionRequested = deletionRequested; }

    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
