package com.zst.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "team_members")
@IdClass(TeamMemberId.class)
public class TeamMember {
    
    @Id
    @Column(name = "team_id")
    private Long teamId;
    
    @Id
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "role_in_team")
    private String roleInTeam;
    
    @Column(name = "joined_at", insertable = false, updatable = false)
    private LocalDateTime joinedAt;

    public Long getTeamId() { return teamId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getRoleInTeam() { return roleInTeam; }
    public void setRoleInTeam(String roleInTeam) { this.roleInTeam = roleInTeam; }
}
