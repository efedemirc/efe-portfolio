package com.efedemirc.portfolio.skill;

import com.efedemirc.portfolio.common.TextLines;
import java.util.List;

/** What the API returns: a category with its skills as a ready-made list. */
public record SkillCategoryResponse(Long id, String name, List<String> skills) {

    static SkillCategoryResponse from(SkillCategory category) {
        return new SkillCategoryResponse(
                category.getId(),
                category.getName(),
                TextLines.toList(category.getSkills())
        );
    }
}
