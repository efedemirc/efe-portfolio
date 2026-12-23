package com.efedemirc.portfolio.skill;

import com.efedemirc.portfolio.common.OrderRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SkillService {

    private static final int SORT_STEP = 10;

    private final SkillCategoryRepository repository;

    public SkillService(SkillCategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SkillCategoryResponse> getAll() {
        return repository.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(SkillCategoryResponse::from)
                .toList();
    }

    @Transactional
    public SkillCategoryResponse create(SkillCategoryRequest request) {
        return SkillCategoryResponse.from(repository.save(new SkillCategory(request, nextSortOrder())));
    }

    @Transactional
    public SkillCategoryResponse update(Long id, SkillCategoryRequest request) {
        SkillCategory item = find(id);
        item.update(request);
        return SkillCategoryResponse.from(item);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    @Transactional
    public void reorder(OrderRequest order) {
        List<SkillCategory> items = repository.findAll();
        if (!order.matches(items.stream().map(SkillCategory::getId).toList())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The list has changed, reload it and try again");
        }
        items.forEach(item -> item.moveTo((order.ids().indexOf(item.getId()) + 1) * SORT_STEP));
    }

    private int nextSortOrder() {
        return repository.findFirstByOrderBySortOrderDesc()
                .map(last -> last.getSortOrder() + SORT_STEP)
                .orElse(SORT_STEP);
    }

    private SkillCategory find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill category not found"));
    }
}
