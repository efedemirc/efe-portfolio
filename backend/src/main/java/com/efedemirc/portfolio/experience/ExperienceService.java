package com.efedemirc.portfolio.experience;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    @Transactional
    public ExperienceResponse create(ExperienceRequest request) {
        return ExperienceResponse.from(repository.save(new Experience(request)));
    }

    @Transactional
    public ExperienceResponse update(Long id, ExperienceRequest request) {
        Experience item = find(id);
        item.update(request);
        return ExperienceResponse.from(item);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Experience find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }
}
