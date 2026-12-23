package com.efedemirc.portfolio.skill;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillCategoryRepository extends JpaRepository<SkillCategory, Long> {

    // The id breaks ties, so categories with the same sort order always keep the same order.
    List<SkillCategory> findAllByOrderBySortOrderAscIdAsc();

    Optional<SkillCategory> findFirstByOrderBySortOrderDesc();
}
