package com.zst.repository;

import com.zst.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {
    List<Team> findByStatus(String status);
    List<Team> findByMentorId(Long mentorId);
    List<Team> findByMentorIdAndMentorStatus(Long mentorId, String mentorStatus);
}
