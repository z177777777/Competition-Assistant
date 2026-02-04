package com.zst.controller;

import com.zst.model.Knowledge;
import com.zst.service.KnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@CrossOrigin(origins = "*")
public class KnowledgeController {
    @Autowired
    private KnowledgeService service;

    @GetMapping
    public List<Knowledge> list(@RequestParam(required = false) String category) {
        if (category != null && !category.equals("全部")) {
            return service.findByCategory(category);
        }
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Knowledge> get(@PathVariable Long id) {
        return service.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Knowledge create(@RequestBody Knowledge k) {
        return service.save(k);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Knowledge> update(@PathVariable Long id, @RequestBody Knowledge k) {
        return service.findById(id).map(existing -> {
            k.setId(id);
            return ResponseEntity.ok(service.save(k));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteById(id);
    }
}
