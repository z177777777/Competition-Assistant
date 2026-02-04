 package com.zst.repository;

import com.zst.model.User;
import com.zst.model.projection.TeacherSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    @Query(value = "SELECT u.id as id, u.username as username, u.email as email, " +
                   "p.display_name as displayName, p.major as major, p.bio as bio, p.skills as skills " +
                   "FROM users u " +
                   "JOIN user_roles ur ON u.id = ur.user_id " +
                   "JOIN roles r ON ur.role_id = r.id " +
                   "LEFT JOIN user_profile p ON u.id = p.user_id " +
                   "WHERE r.code IN (:roleCodes)", nativeQuery = true)
    List<TeacherSummary> findTeachers(@Param("roleCodes") List<String> roleCodes);

    @Query(value = "SELECT u.id as id, u.username as username, u.email as email, u.status as status, " +
                   "GROUP_CONCAT(r.code) as role " +
                   "FROM users u " +
                   "LEFT JOIN user_roles ur ON u.id = ur.user_id " +
                   "LEFT JOIN roles r ON ur.role_id = r.id " +
                   "GROUP BY u.id", nativeQuery = true)
    List<com.zst.model.projection.AdminUserDTO> findAllUsersWithRoles();
}
