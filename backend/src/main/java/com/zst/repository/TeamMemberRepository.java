package com.zst.repository;

import com.zst.model.TeamMember;
import com.zst.model.TeamMemberId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, TeamMemberId> {
    long countByTeamId(Long teamId);
    java.util.List<TeamMember> findByUserId(Long userId);
}
