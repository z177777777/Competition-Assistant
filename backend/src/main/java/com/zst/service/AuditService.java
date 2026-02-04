package com.zst.service;

import com.zst.model.AuditLog;
import com.zst.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AuditService {

    @Autowired
    private AuditLogRepository repository;

    @Autowired
    private com.zst.repository.UserRepository userRepository;
    
    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Transactional
    public void log(Long userId, String username, String action, String detail) {
        log(userId, username, action, detail, null, null, null);
    }

    @Transactional
    public void log(Long userId, String username, String action, String detail, Long entityId, String entityType, Object previousStateObj) {
        String previousState = null;
        if (previousStateObj != null) {
            try { previousState = objectMapper.writeValueAsString(previousStateObj); } 
            catch(Exception e) {}
        }
        AuditLog log = new AuditLog(userId, username, action, detail, entityId, entityType, previousState);
        repository.save(log);
    }
    
    @Transactional
    public boolean rollback(Long logId) {
        AuditLog log = repository.findById(logId)
                .orElseThrow(() -> new RuntimeException("Log not found"));
        
        if (log.getPreviousState() == null) {
            throw new RuntimeException("No rollback data available for this log");
        }
        
        try {
            if ("USER".equals(log.getEntityType())) {
               com.zst.model.User oldUser = objectMapper.readValue(log.getPreviousState(), com.zst.model.User.class);
               // Restore properties that are safe to restore (avoid overwriting passwords if not intended)
               userRepository.findById(log.getEntityId()).ifPresent(user -> {
                   user.setUsername(oldUser.getUsername());
                   user.setEmail(oldUser.getEmail());
                   user.setStatus(oldUser.getStatus());
                   // user.setRole() logic might be complex if roles are separate, assuming User entity has role field or we just revert basics
                   // Update: User entity doesn't have role directly, it's ManyToMany. 
                   // Simplification: Restore basic fields.
                   userRepository.save(user);
               });
               return true;
            }
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
        return false;
    }

    public List<AuditLog> getLatestLogs() {
        return repository.findTop50ByOrderByCreatedAtDesc();
    }
}
