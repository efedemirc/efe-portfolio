package com.efedemirc.portfolio.project;

import com.efedemirc.portfolio.common.OrderRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProjectService {

    private static final int SORT_STEP = 10;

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

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        return ProjectResponse.from(repository.save(new Project(request, nextSortOrder())));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project item = find(id);
        item.update(request);
        return ProjectResponse.from(item);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    @Transactional
    public void reorder(OrderRequest order) {
        List<Project> items = repository.findAll();
        if (!order.matches(items.stream().map(Project::getId).toList())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The list has changed, reload it and try again");
        }
        items.forEach(item -> item.moveTo((order.ids().indexOf(item.getId()) + 1) * SORT_STEP));
    }

    private int nextSortOrder() {
        return repository.findFirstByOrderBySortOrderDesc()
                .map(last -> last.getSortOrder() + SORT_STEP)
                .orElse(SORT_STEP);
    }

    private Project find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }
}
