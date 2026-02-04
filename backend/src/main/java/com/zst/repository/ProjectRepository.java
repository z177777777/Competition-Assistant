package com.zst.repository;

import com.zst.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    // Find projects by team ID
    List<Project> findByTeamId(Long teamId);

    // Find projects where user is a member of the team OR is the approved mentor
    @Query(value = "SELECT DISTINCT p.* FROM projects p " +
                   "LEFT JOIN team_members tm ON p.team_id = tm.team_id " +
                   "LEFT JOIN teams t ON p.team_id = t.id " +
                   "WHERE tm.user_id = :userId OR (t.mentor_id = :userId AND t.mentor_status = 'APPROVED')", nativeQuery = true)
    List<Project> findByUserId(Long userId);
}
