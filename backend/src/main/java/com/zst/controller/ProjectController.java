package com.zst.controller;

import com.zst.model.Project;
import com.zst.dto.ProjectDetailDTO;
import com.zst.service.ProjectService;
import com.zst.repository.TeamRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "*")
public class ProjectController {

    @Autowired
    private ProjectService service;

    @Autowired
    private TeamRepository teamRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping
    public List<ProjectDetailDTO> list(@RequestParam(required = false) Long userId) {
        List<Project> projects;
        if (userId != null) {
            projects = service.findByUserId(userId);
        } else {
            projects = service.findAll();
        }
        
        return projects.stream().map(p -> {
            ProjectDetailDTO dto = new ProjectDetailDTO(p);
            teamRepository.findById(p.getTeamId()).ifPresent(team -> {
                dto.setLeaderId(team.getLeaderId());
                dto.setMentorId(team.getMentorId());
                dto.setTeamName(team.getName());
                dto.setMentorStatus(team.getMentorStatus());
                try {
                    if (team.getMetadata() != null) {
                        JsonNode root = objectMapper.readTree(team.getMetadata());
                        if (root.has("mentor")) dto.setMentorName(root.get("mentor").asText()); 
                        // Note: Previous logic in TeamService used 'mentor', check field name
                        if (root.has("mentorName")) dto.setMentorName(root.get("mentorName").asText());
                        
                        if (root.has("currentMembers")) dto.setMemberCount(root.get("currentMembers").asInt());
                    }
                } catch (Exception e) {
                    // ignore json error
                }
            });
            return dto;
        }).collect(Collectors.toList());
    }

    @PostMapping
    public Project create(@RequestBody Project project) {
        return service.save(project);
    }
}
