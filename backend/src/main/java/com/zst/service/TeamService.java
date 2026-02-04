package com.zst.service;

import com.zst.model.Team;
import com.zst.model.TeamMember;
import com.zst.model.TeamMemberId;
import com.zst.model.Project;
import com.zst.model.TeamRequest;
import com.zst.repository.TeamRequestRepository;
import com.zst.repository.TeamRepository;
import com.zst.repository.TeamMemberRepository;
import com.zst.repository.ProjectRepository;
import com.zst.repository.UserRepository;
import com.zst.model.User;
import com.zst.model.projection.TeacherSummary; // Helper if needed, but repository returns Entity for normal findById
import com.fasterxml.jackson.databind.ObjectMapper; // For metadata update
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Map;

@Service
public class TeamService {

    @Autowired
    private TeamRepository repository;
    
    @Autowired
    private TeamRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.zst.repository.UserProfileRepository profileRepository;

    @Autowired
    private TeamMemberRepository memberRepository;

    @Autowired
    private ProjectRepository projectRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Team> findAll() {
        return repository.findAll();
    }

    public List<Team> findOpen() {
        return repository.findByStatus("OPEN");
    }

    public Optional<Team> findById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Team createTeam(Team team) {
        // 1. Save Team
        if (team.getStatus() == null) team.setStatus("OPEN");
        Team saved = repository.save(team);
        
        // 2. Add Leader as Member if leaderId is present
        if (saved.getLeaderId() != null) {
            addMember(saved.getId(), saved.getLeaderId(), "leader");
        }
        
        // 3. Auto-create Project Workspace
        Project project = new Project();
        project.setTeamId(saved.getId());
        project.setTitle(saved.getName() + " - 项目空间");
        project.setDescription("自动创建的项目协作空间");
        // Using a valid JSON object string for compatibility
        project.setProgress("{\"percent\": 0}"); 
        projectRepository.save(project);
        
        return saved;
    }

    public Team save(Team team) {
        return repository.save(team);
    }
    

    
    @Transactional
    public void addMember(Long teamId, Long userId, String role) {
        // 1. Check if already exists
        if (memberRepository.existsById(new TeamMemberId(teamId, userId))) {
            return;
        }

        // 2. Add member record
        TeamMember tm = new TeamMember();
        tm.setTeamId(teamId);
        tm.setUserId(userId);
        tm.setRoleInTeam(role);
        memberRepository.save(tm);
        
        // 3. Update Team currentMembers count in metadata
        repository.findById(teamId).ifPresent(team -> {
             try {
                 String json = team.getMetadata();
                 ObjectNode node;
                 if (json == null || json.isEmpty()) {
                     node = objectMapper.createObjectNode();
                 } else {
                     node = (ObjectNode) objectMapper.readTree(json);
                 }
                 
                 long actualCount = memberRepository.countByTeamId(teamId);
                 node.put("currentMembers", actualCount);
                 
                 team.setMetadata(objectMapper.writeValueAsString(node));
                 
                 // If team is full, update status? (Optional, based on maxMembers)
                 
                 repository.save(team);
             } catch (Exception e) {
                 e.printStackTrace();
             }
        });
    }
    
    @Transactional
    public Team requestMentor(Long teamId, Long mentorId) {
        Team team = repository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        
        userRepository.findById(mentorId)
                .orElseThrow(() -> new RuntimeException("Mentor not found"));

        team.setMentorId(mentorId);
        team.setMentorStatus("PENDING");
        return repository.save(team);
    }

    @Transactional
    public Team responseMentor(Long teamId, Long mentorId, String status) {
        Team team = repository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        
        if (team.getMentorId() == null || !team.getMentorId().equals(mentorId)) {
            throw new RuntimeException("This team has not requested this mentor");
        }
        
        team.setMentorStatus(status);
        
        if ("APPROVED".equals(status)) {
            User mentor = userRepository.findById(mentorId).orElse(null);
            if (mentor != null) {
                try {
                     String json = team.getMetadata();
                     if (json == null) json = "{}";
                     ObjectNode node = (ObjectNode) objectMapper.readTree(json);
                     
                     String mentorName = mentor.getUsername();
                     // Try to get display name from profile
                     com.zst.model.UserProfile profile = profileRepository.findById(mentorId).orElse(null);
                     if (profile != null && profile.getDisplayName() != null && !profile.getDisplayName().isEmpty()) {
                         mentorName = profile.getDisplayName();
                     }
                     
                     node.put("mentor", mentorName);
                     team.setMetadata(objectMapper.writeValueAsString(node));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } 
        return repository.save(team);
    }
    
    public List<Team> findByMentorId(Long mentorId) {
        return repository.findByMentorIdAndMentorStatus(mentorId, "PENDING");
    }
    
    @Transactional
    public void requestToJoin(Long teamId, Long userId) {
        Team team = repository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        // Check if team is full
        try {
            String json = team.getMetadata();
            if (json != null && !json.isEmpty()) {
                com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(json);
                if (node.has("maxMembers")) {
                    int max = node.get("maxMembers").asInt();
                    long current = memberRepository.countByTeamId(teamId);
                    if (current >= max) {
                        throw new RuntimeException("人员已满，申请失败，请选择其他队伍");
                    }
                }
            }
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Check if already a member
        if (memberRepository.existsById(new TeamMemberId(teamId, userId))) {
            throw new RuntimeException("User is already a member");
        }
        // Check if request pending
        Optional<TeamRequest> existing = requestRepository.findByTeamIdAndUserId(teamId, userId);
        if (existing.isPresent() && "PENDING".equals(existing.get().getStatus())) {
            throw new RuntimeException("Request already pending");
        }
        
        TeamRequest req = new TeamRequest();
        req.setTeamId(teamId);
        req.setUserId(userId);
        req.setStatus("PENDING");
        req.setMessage("申请加入");
        requestRepository.save(req);
    }

    public List<TeamRequest> getTeamRequests(Long teamId) {
        List<TeamRequest> requests = requestRepository.findByTeamId(teamId);
        // Populate transient username
        for (TeamRequest req : requests) {
            userRepository.findById(req.getUserId()).ifPresent(u -> 
                req.setUsername(u.getUsername())
            );
        }
        return requests;
    }

    public List<Map<String, Object>> getTeamMembers(Long teamId) {
        List<TeamMember> members = memberRepository.findAll().stream() // Ideally findByTeamId
            .filter(m -> m.getTeamId().equals(teamId))
            .toList();
        
        return members.stream().map(m -> {
            User u = userRepository.findById(m.getUserId()).orElse(null);
            if (u == null) return null;
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", u.getId());
            map.put("username", u.getUsername());
            map.put("role", m.getRoleInTeam());
            return map;
        }).filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toList());
    }
    
    public List<TeamRequest> getUserRequests(Long userId) {
        return requestRepository.findByUserId(userId);
    }
    
    public List<TeamMember> getUserMemberships(Long userId) {
        return memberRepository.findByUserId(userId);
    }

    public List<Map<String, Object>> getUserTeamsDetailed(Long userId) {
        List<TeamMember> memberships = memberRepository.findByUserId(userId);
        return memberships.stream().map(m -> {
            Optional<Team> teamOpt = repository.findById(m.getTeamId());
            if (teamOpt.isEmpty()) return null;
            Team team = teamOpt.get();
            
            String desc = "";
            String competitionName = "自主项目";
            try {
                if (team.getMetadata() != null) {
                   com.fasterxml.jackson.databind.JsonNode node = objectMapper.readTree(team.getMetadata());
                   if (node.has("description")) desc = node.get("description").asText();
                   if (node.has("competitionName")) {
                       String cn = node.get("competitionName").asText();
                       if (cn != null && !cn.isEmpty() && !"null".equals(cn)) competitionName = cn;
                   }
                }
            } catch(Exception e) {}

            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", team.getId());
            map.put("name", team.getName());
            map.put("role", m.getRoleInTeam()); // "leader" or "member"
            map.put("desc", desc);
            map.put("competitionId", team.getCompetitionId());
            map.put("competitionName", competitionName);
            map.put("status", team.getStatus());
            map.put("createdAt", team.getId()); // approximation if createdAt is null, or use real date if entity has it working
            return map;
        }).filter(java.util.Objects::nonNull).collect(java.util.stream.Collectors.toList());
    }
    
    @Transactional
    public void deleteById(Long id) {
        // Cascade delete members and requests
        // Note: Projects might be tied to team. This logic depends on business requirement.
        // Assuming we delete team -> we should maybe delete the project or unset team_id in project?
        // For now, let's delete members and requests.
        
        List<TeamMember> members = memberRepository.findAll().stream().filter(m -> m.getTeamId().equals(id)).toList();
        memberRepository.deleteAll(members);
        
        List<TeamRequest> requests = requestRepository.findByTeamId(id);
        requestRepository.deleteAll(requests);
        
        repository.deleteById(id);
    }
    public void requestDeletion(Long id) {
        repository.findById(id).ifPresent(team -> {
            team.setDeletionRequested(true);
            repository.save(team);
        });
    }
    @Transactional
    public void respondToRequest(Long requestId, boolean approve) {
        TeamRequest req = requestRepository.findById(requestId).orElseThrow();
        if (!"PENDING".equals(req.getStatus())) return;
        
        req.setStatus(approve ? "APPROVED" : "REJECTED");
        requestRepository.save(req);
        
        if (approve) {
            addMember(req.getTeamId(), req.getUserId(), "member");
        }
    }
}
