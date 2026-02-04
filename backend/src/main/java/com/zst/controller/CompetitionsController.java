package com.zst.controller;

import com.zst.model.Competition;
import com.zst.service.CompetitionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/competitions")
@CrossOrigin(origins = "*") // Allow frontend access
public class CompetitionsController {

  @Autowired
  private CompetitionService service;

  @GetMapping
  public List<Competition> list() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Competition> get(@PathVariable Long id) {
    return service.findById(id)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public Competition create(@RequestBody Competition competition) {
    if (competition.getStatus() == null) {
      competition.setStatus("DRAFT");
    }
    // temporary default organizer
    if (competition.getOrganizerId() == null) {
        competition.setOrganizerId(1L);
    }
    return service.save(competition);
  }
  
  @PutMapping("/{id}")
  public ResponseEntity<Competition> update(@PathVariable Long id, @RequestBody Competition competition) {
      return service.findById(id)
          .map(existing -> {
              // Ensure critical fields are preserved if missing
              if (competition.getOrganizerId() == null) {
                  competition.setOrganizerId(existing.getOrganizerId());
              }
              if (competition.getCreatedAt() == null) {
                  competition.setCreatedAt(existing.getCreatedAt());
              }
              // Preserve other fields if necessary, or just rely on 'competition' being full
              
              competition.setId(id);
              return ResponseEntity.ok(service.save(competition));
          })
          .orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
      service.deleteById(id);
      return ResponseEntity.ok().build();
  }
}
