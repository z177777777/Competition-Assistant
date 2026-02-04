package com.zst.controller;

import com.zst.model.Team;
import com.zst.model.TeamRequest;
import com.zst.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@CrossOrigin(origins = "*")
public class TeamController {

    @Autowired
    private TeamService service;

    @GetMapping
    public List<Team> list() {
        return service.findAll();
    }

    @PostMapping
    public Team create(@RequestBody Team team) {
        // Use service.createTeam for transactional business logic (add member, create project)
        try {
            return service.createTeam(team);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
    
    @PostMapping("/{id}/join")
    public ResponseEntity<String> joinTeam(@PathVariable Long id, @RequestParam Long userId) {
        try {
            service.requestToJoin(id, userId);
            return ResponseEntity.ok("Request sent");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/requests")
    public List<TeamRequest> getRequests(@PathVariable Long id) {
        return service.getTeamRequests(id);
    }
    
    @GetMapping("/{id}/members")
    public List<?> getMembers(@PathVariable Long id) {
        return service.getTeamMembers(id);
    }
    
    @GetMapping("/my-requests")
    public List<TeamRequest> getMyRequests(@RequestParam Long userId) {
        return service.getUserRequests(userId);
    }
    
    @GetMapping("/my-memberships")
    public List<com.zst.model.TeamMember> getMyMemberships(@RequestParam Long userId) {
        return service.getUserMemberships(userId);
    }

    @GetMapping("/user/{userId}/detailed")
    public List<java.util.Map<String, Object>> getUserTeamsDetailed(@PathVariable Long userId) {
        return service.getUserTeamsDetailed(userId);
    }

    @PostMapping("/requests/{requestId}/respond")
    public ResponseEntity<Void> respondToRequest(@PathVariable Long requestId, @RequestParam boolean approve) {
        service.respondToRequest(requestId, approve);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/request-deletion")
    public ResponseEntity<Void> requestDeletion(@PathVariable Long id) {
        service.requestDeletion(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/request-mentor")
    public Team requestMentor(@PathVariable Long id, @RequestParam Long mentorId) {
        return service.requestMentor(id, mentorId);
    }

    @PostMapping("/{id}/respond-mentor")
    public Team respondMentor(@PathVariable Long id, @RequestParam Long mentorId, @RequestParam String status) {
        return service.responseMentor(id, mentorId, status);
    }

    @GetMapping("/mentor-requests")
    public List<Team> getMentorRequests(@RequestParam Long mentorId) {
        return service.findByMentorId(mentorId);
    }
}
