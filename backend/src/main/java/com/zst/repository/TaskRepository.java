package com.zst.repository;

import com.zst.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssigneeId(Long assigneeId);
    List<Task> findByProjectIdAndType(Long projectId, String type);

    @Query(value = "SELECT DISTINCT tk.* FROM tasks tk " +
           "JOIN projects p ON tk.project_id = p.id " +
           "JOIN teams t ON p.team_id = t.id " +
           "LEFT JOIN team_members tm ON t.id = tm.team_id " +
           "WHERE tk.assignee_id = :userId " +
           "   OR tk.creator_id = :userId " +
           "   OR t.leader_id = :userId " +
           "   OR tm.user_id = :userId " +
           "   OR (t.mentor_id = :userId AND t.mentor_status = 'APPROVED')", nativeQuery = true)
    List<Task> findAllRelevantTasks(Long userId);
}
