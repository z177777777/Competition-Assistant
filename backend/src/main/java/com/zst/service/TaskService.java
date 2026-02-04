package com.zst.service;

import com.zst.model.Task;
import com.zst.repository.TaskRepository;
import com.zst.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository repository;
    
    @Autowired
    private UserRepository userRepository;

    public List<Task> findByProjectId(Long projectId) {
        List<Task> tasks = repository.findByProjectId(projectId);
        tasks.forEach(this::populateNames);
        return tasks;
    }

    public List<Task> findByAssigneeId(Long assigneeId) {
        List<Task> tasks = repository.findByAssigneeId(assigneeId);
        tasks.forEach(this::populateNames);
        return tasks;
    }
    
    public List<Task> findAllRelevantTasks(Long userId) {
        List<Task> tasks = repository.findAllRelevantTasks(userId);
        tasks.forEach(this::populateNames);
        return tasks;
    }

    public Task save(Task task) {
        if (task.getStatus() == null) {
            task.setStatus("PENDING");
        }
        return repository.save(task);
    }
    
    public void delete(Long id) {
        repository.deleteById(id);
    }
    
    private void populateNames(Task task) {
        if (task.getAssigneeId() != null) {
            userRepository.findById(task.getAssigneeId())
                .ifPresent(u -> task.setAssigneeName(u.getUsername())); 
        }
        if (task.getCreatorId() != null) {
            userRepository.findById(task.getCreatorId())
                .ifPresent(u -> task.setCreatorName(u.getUsername())); 
        }
    }
}
