package com.efedemirc.portfolio.project;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    private final ProjectRepository repository;

    public ProjectService(ProjectRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(ProjectResponse::from)
                .toList();
    }
}
