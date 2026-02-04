package com.zst.repository;

import com.zst.model.TeamRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TeamRequestRepository extends JpaRepository<TeamRequest, Long> {
    List<TeamRequest> findByTeamId(Long teamId);
    List<TeamRequest> findByUserId(Long userId);
    Optional<TeamRequest> findByTeamIdAndUserId(Long teamId, Long userId);
}
