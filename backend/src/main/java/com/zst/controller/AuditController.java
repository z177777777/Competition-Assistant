package com.zst.controller;

import com.zst.model.AuditLog;
import com.zst.service.AuditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "*")
public class AuditController {

    @Autowired
    private AuditService service;

    @GetMapping("/logs")
    public List<AuditLog> getLogs() {
        return service.getLatestLogs();
    }
    
    @PostMapping("/{logId}/rollback")
    public org.springframework.http.ResponseEntity<?> rollback(@PathVariable Long logId) {
        try {
            boolean success = service.rollback(logId);
            if (success) {
                // Log the rollback itself
                service.log(null, "System", "ROLLBACK", "Rolled back change from log #" + logId);
                return org.springframework.http.ResponseEntity.ok("Rollback successful");
            }
            return org.springframework.http.ResponseEntity.badRequest().body("Rollback failed or not supported for this type");
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
