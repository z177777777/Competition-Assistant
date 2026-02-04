package com.zst.service;

import com.zst.model.Competition;
import com.zst.repository.CompetitionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompetitionService {

    @Autowired
    private CompetitionRepository repository;

    public List<Competition> findAll() {
        return repository.findAll();
    }

    public List<Competition> findPublished() {
        return repository.findByStatus("PUBLISHED");
    }

    public Optional<Competition> findById(Long id) {
        return repository.findById(id);
    }

    public Competition save(Competition competition) {
        return repository.save(competition);
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
