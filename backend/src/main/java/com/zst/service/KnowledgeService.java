package com.zst.service;

import com.zst.model.Knowledge;
import com.zst.repository.KnowledgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class KnowledgeService {
    @Autowired
    private KnowledgeRepository repository;

    public List<Knowledge> findAll() { return repository.findAll(); }
    public Optional<Knowledge> findById(Long id) { return repository.findById(id); }
    public Knowledge save(Knowledge k) { return repository.save(k); }
    public void deleteById(Long id) { repository.deleteById(id); }
    public List<Knowledge> findByCategory(String category) { return repository.findByCategory(category); }
}
