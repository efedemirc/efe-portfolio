package com.efedemirc.portfolio.project;

import com.efedemirc.portfolio.common.TextLines;
import java.util.List;

/** What the API returns. The list is already sorted, so the sort order itself is not exposed. */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        List<String> technologies,
        String githubUrl,
        int year
) {
    static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                TextLines.toList(project.getTechnologies()),
                project.getGithubUrl(),
                project.getYear()
        );
    }
}
