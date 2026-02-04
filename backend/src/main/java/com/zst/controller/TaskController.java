package com.zst.controller;

import com.zst.model.Task;
import com.zst.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService service;

    @GetMapping
    public List<Task> list(@RequestParam(required = false) Long projectId, 
                           @RequestParam(required = false) Long assigneeId,
                           @RequestParam(required = false) Long userId) {
        if (userId != null) {
            return service.findAllRelevantTasks(userId);
        }
        if (projectId != null) {
            return service.findByProjectId(projectId);
        }
        if (assigneeId != null) {
            return service.findByAssigneeId(assigneeId);
        }
        return List.of();
    }

    @PostMapping
    public Task create(@RequestBody Task task) {
        return service.save(task);
    }
    
    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @RequestBody Task task) {
        task.setId(id);
        return service.save(task);
    }
    
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
