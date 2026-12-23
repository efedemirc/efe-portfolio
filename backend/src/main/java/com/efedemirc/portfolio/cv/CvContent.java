package com.efedemirc.portfolio.cv;

import com.efedemirc.portfolio.experience.ExperienceResponse;
import com.efedemirc.portfolio.profile.ProfileResponse;
import com.efedemirc.portfolio.project.ProjectResponse;
import com.efedemirc.portfolio.skill.SkillCategoryResponse;
import java.util.List;

/** Everything that is printed on the CV: the same data the site shows. */
record CvContent(
        ProfileResponse profile,
        List<ExperienceResponse> experience,
        List<ProjectResponse> projects,
        List<SkillCategoryResponse> skills
) {
}
