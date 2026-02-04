package com.zst.controller;

import com.zst.model.User;
import com.zst.model.projection.TeacherSummary;
import com.zst.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.zst.repository.UserProfileRepository userProfileRepository;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    
    @Autowired
    private com.zst.service.AuditService auditService;

    @GetMapping("/teachers")
    public List<TeacherSummary> getTeachers() {
        return userRepository.findTeachers(java.util.Arrays.asList("ROLE_TUTOR", "ROLE_TEACHER"));
    }

    @GetMapping
    public List<com.zst.model.projection.AdminUserDTO> getAllUsers() {
        return userRepository.findAllUsersWithRoles();
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}/status")
    public void toggleStatus(@org.springframework.web.bind.annotation.PathVariable Long id, @org.springframework.web.bind.annotation.RequestParam Integer status) {
        userRepository.findById(id).ifPresent(user -> {
            user.setStatus(status);
            userRepository.save(user);
        });
    }
    
    @GetMapping("/profile")
    public java.util.Map<String, Object> getProfile(@org.springframework.web.bind.annotation.RequestParam Long userId) {
        com.zst.model.UserProfile profile = userProfileRepository.findById(userId).orElse(new com.zst.model.UserProfile(userId));
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        
        // Convert profile to map to merge
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.Map<String, Object> profileMap = mapper.convertValue(profile, new com.fasterxml.jackson.core.type.TypeReference<java.util.Map<String, Object>>() {});
            result.putAll(profileMap);
        } catch (Exception e) {
            // fallback
        }
        
        // Add email from User entity
        userRepository.findById(userId).ifPresent(u -> {
           result.put("email", u.getEmail());
           result.put("accountStatus", u.getStatus());
        });
        
        return result; 
    }
    
    @org.springframework.web.bind.annotation.PostMapping("/change-password")
    public org.springframework.http.ResponseEntity<?> changePassword(@org.springframework.web.bind.annotation.RequestBody java.util.Map<String, Object> payload) {
        Long userId = Long.valueOf(payload.get("userId").toString());
        String oldPwd = (String) payload.get("oldPassword");
        String newPwd = (String) payload.get("newPassword");
        
        return userRepository.findById(userId).map(user -> {
            boolean match = user.getPasswordHash() != null && user.getPasswordHash().equals(oldPwd);
            if (!match) {
                return org.springframework.http.ResponseEntity.badRequest().body("旧密码错误");
            }
            user.setPasswordHash(newPwd);
            userRepository.save(user);
            return org.springframework.http.ResponseEntity.ok().build();
        }).orElse(org.springframework.http.ResponseEntity.notFound().build());
    }

    @org.springframework.web.bind.annotation.PostMapping("/profile")
    public com.zst.model.UserProfile updateProfile(@org.springframework.web.bind.annotation.RequestBody com.zst.model.UserProfile profile) {
        return userProfileRepository.save(profile);
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}/reset-password")
    public org.springframework.http.ResponseEntity<?> resetPassword(@org.springframework.web.bind.annotation.PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setPasswordHash("123456");
            userRepository.save(user);
            return org.springframework.http.ResponseEntity.ok().build();
        }).orElse(org.springframework.http.ResponseEntity.notFound().build());
    }

    @org.springframework.web.bind.annotation.PutMapping("/{id}")
    @org.springframework.transaction.annotation.Transactional
    public org.springframework.http.ResponseEntity<?> updateUser(@org.springframework.web.bind.annotation.PathVariable Long id, @org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> payload) {
        return userRepository.findById(id).map(user -> {
            
            // Capture state for audit rollback
            // Ideally we clone the object, or serialize to JSON now
            com.zst.model.User stateBefore = new com.zst.model.User();
            stateBefore.setId(user.getId());
            stateBefore.setUsername(user.getUsername());
            stateBefore.setEmail(user.getEmail());
            stateBefore.setStatus(user.getStatus());
            // stateBefore.setRoles(...) // omitted for simplicity in this turn

            // Update basic info
            if (payload.containsKey("username")) user.setUsername(payload.get("username"));
            if (payload.containsKey("email")) user.setEmail(payload.get("email"));
            if (payload.containsKey("status")) user.setStatus(Integer.parseInt(payload.get("status")));
            userRepository.save(user);

            // Update role if present
            if (payload.containsKey("role")) {
                 String roleStr = payload.get("role"); // "student", "teacher", "admin"
                 String roleCode = "ROLE_STUDENT";
                 if ("teacher".equals(roleStr)) roleCode = "ROLE_TUTOR";
                 else if ("admin".equals(roleStr)) roleCode = "ROLE_ADMIN";
                 
                 // Remove existing roles
                 jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", user.getId());
                 
                 // Add new role
                 // Note: This relies on roles table having these codes. 
                 // Assuming roles table ID lookup via subquery
                 String sql = "INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) " +
                              "SELECT ?, id, 'GLOBAL', 0 FROM roles WHERE code = ?";
                 jdbcTemplate.update(sql, user.getId(), roleCode);
            }
            
            auditService.log(id, user.getUsername(), "UPDATE_USER", "Updated details via admin", user.getId(), "USER", stateBefore);

            return org.springframework.http.ResponseEntity.ok().build();
        }).orElse(org.springframework.http.ResponseEntity.notFound().build());
    }

    @org.springframework.web.bind.annotation.DeleteMapping("/{id}")
    public org.springframework.http.ResponseEntity<?> deleteUser(@org.springframework.web.bind.annotation.PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            return org.springframework.http.ResponseEntity.notFound().build();
        }
        try {
            String username = userRepository.findById(id).map(User::getUsername).orElse("Unknown");
            userRepository.deleteById(id);
            auditService.log(null, "System", "DELETE_USER", "Deleted user " + username + " (ID:" + id + ")");
            return org.springframework.http.ResponseEntity.ok().build();
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.badRequest().body("Delete failed: User may have associated data.");
        }
    }
}
