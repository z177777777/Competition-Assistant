package com.zst.controller;

import com.zst.model.User;
import com.zst.model.UserProfile;
import com.zst.repository.UserProfileRepository;
import com.zst.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/api/auth/test")
    public String hello() { return "hello"; }

    @PostMapping("/api/auth/register")
    @Transactional
    public Map<String, Object> register(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        String email = payload.get("email");
        String roleStr = payload.getOrDefault("role", "student"); // Default to student
        
        Map<String, Object> response = new HashMap<>();
        
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        
        User user = new User();
        user.setUsername(username);
        // In production use password encoder
        user.setPasswordHash(password);
        user.setEmail(email);
        user.setStatus(1); // Active
        userRepository.save(user);
        
        // Create User Profile
        UserProfile profile = new UserProfile(user.getId());
        profile.setDisplayName(username); // Default display name
        profile.setMajor("未设置");
        profile.setSchool("智赛理工大学");
        userProfileRepository.save(profile);

        // Assign Role (Insert into user_roles)
        // Check V1__users_roles.sql or seed_data.sql for ID.
        // Student=1, Tutor=2, Org=3, Admin=4 (Based on typical auto-increment order if seeded)
        // But safer to lookup.
        String roleCode = "ROLE_STUDENT";
        if ("teacher".equals(roleStr)) roleCode = "ROLE_TUTOR";
        // else if ("admin".equals(roleStr)) roleCode = "ROLE_ADMIN"; // Admin creation disabled by policy
        
        try {
             String sql = "INSERT INTO user_roles (user_id, role_id, scope_type, scope_id) " +
                          "SELECT ?, id, 'GLOBAL', 0 FROM roles WHERE code = ?";
             int rows = jdbcTemplate.update(sql, user.getId(), roleCode);
             if (rows == 0) {
                 throw new RuntimeException("Role " + roleCode + " not found in database.");
             }
        } catch (Exception e) {
             // Log the error but don't crash registration? 
             // Ideally we SHOULD crash if role assignment fails, so user knows something is wrong.
             // But for now, let's log and rethrow or at least make it visible.
             System.err.println("CRITICAL: Failed to assign role " + roleCode + " to user " + user.getId() + ": " + e.getMessage());
             // Throwing ensures the transaction (if any) might rollback or frontend sees 500
             throw new RuntimeException("Failed to assign role: " + e.getMessage());
        }
        
        response.put("status", "ok");
        response.put("message", "User registered successfully");
        return response;
    }


    @PostMapping("/api/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        Map<String, Object> response = new HashMap<>();
        
        // Find user by username
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // Check if user is banned
            if (user.getStatus() != null && user.getStatus() != 1) {
                 response.put("status", "error");
                 response.put("message", "账户状态异常");
                 return response;
            }

            // Use exact password match (removed test backdoor)
            boolean pwdMatch = user.getPasswordHash() != null && user.getPasswordHash().equals(password);
            
            if (pwdMatch) {
                response.put("status", "ok");
                response.put("token", "token-" + user.getId() + "-" + System.currentTimeMillis());
                
                String role = "student"; // Default
                
                // Get role from DB
                try {
                    String roleCode = jdbcTemplate.queryForObject(
                        "SELECT r.code FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ? LIMIT 1",
                        String.class,
                        user.getId()
                    );
                    
                    if ("ROLE_TUTOR".equals(roleCode)) role = "teacher";
                    else if ("ROLE_ADMIN".equals(roleCode)) role = "admin";
                    else if ("ROLE_STUDENT".equals(roleCode)) role = "student";
                } catch (Exception e) {
                    // Fallback to name-based inference if no role in DB
                    if ("admin".equals(username)) role = "admin";
                    else if (username.startsWith("teacher") || username.startsWith("tutor")) role = "teacher";
                }
                
                response.put("user", Map.of(
                    "id", user.getId(), 
                    "username", user.getUsername(), 
                    "role", role, 
                    "email", user.getEmail() != null ? user.getEmail() : "",
                    "avatar", "https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
                ));
                return response;
            }
        }
        
        response.put("status", "error");
        response.put("message", "用户名或密码错误");
        return response;
    }
}

