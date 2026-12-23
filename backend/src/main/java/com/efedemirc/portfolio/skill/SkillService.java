package com.efedemirc.portfolio.skill;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SkillService {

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
}
