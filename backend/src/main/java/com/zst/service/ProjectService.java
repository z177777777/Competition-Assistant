package com.zst.service;

import com.zst.model.Project;
import com.zst.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectService {
    @Autowired
    private ProjectRepository repository;

    public List<Project> findAll() { return repository.findAll(); }
    public List<Project> findByUserId(Long userId) { return repository.findByUserId(userId); }
    public Project save(Project p) { return repository.save(p); }
    public Optional<Project> findById(Long id) { return repository.findById(id); }
}
