package com.efedemirc.portfolio.skill;

import com.efedemirc.portfolio.common.InputText;
import com.efedemirc.portfolio.common.TextItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** What the admin sends to create or replace a skill category. The position is changed separately. */
public record SkillCategoryRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Size(min = 1, max = 30) List<@TextItem @Size(max = 500) String> skills
) {
    public SkillCategoryRequest {
        name = InputText.clean(name);
        skills = InputText.clean(skills);
    }
}
