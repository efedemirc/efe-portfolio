package com.efedemirc.portfolio.experience;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExperienceService {

    private final ExperienceRepository repository;

    public ExperienceService(ExperienceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ExperienceResponse> getAll() {
        return repository.findAllByOrderByStartDateDescIdDesc().stream()
                .map(ExperienceResponse::from)
                .toList();
    }
}
