package com.zst.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String username;
    private String action;
    
    @Column(columnDefinition = "TEXT")
    private String detail;
    
    // Support rollback
    private Long entityId;
    private String entityType;
    
    @Column(columnDefinition = "TEXT")
    private String previousState; // JSON
    
    @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt = LocalDateTime.now();

    public AuditLog() {}

    public AuditLog(Long userId, String username, String action, String detail, Long entityId, String entityType, String previousState) {
        this.userId = userId;
        this.username = username;
        this.action = action;
        this.detail = detail;
        this.entityId = entityId;
        this.entityType = entityType;
        this.previousState = previousState;
        this.createdAt = LocalDateTime.now();
    }
    
    // Legacy constructor
    public AuditLog(Long userId, String username, String action, String detail) {
        this(userId, username, action, detail, null, null, null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getPreviousState() { return previousState; }
    public void setPreviousState(String previousState) { this.previousState = previousState; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
