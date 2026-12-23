package com.efedemirc.portfolio.experience;

import java.time.LocalDate;
import java.util.List;

/**
 * What the API returns. The description is stored as text with one bullet point per line
 * and split here, so every client gets the same ready-made list.
 */
public record ExperienceResponse(
        Long id,
        String companyName,
        String jobTitle,
        String location,
        LocalDate startDate,
        LocalDate endDate,
        List<String> highlights
) {
    static ExperienceResponse from(Experience experience) {
        return new ExperienceResponse(
                experience.getId(),
                experience.getCompanyName(),
                experience.getJobTitle(),
                experience.getLocation(),
                experience.getStartDate(),
                experience.getEndDate(),
                toHighlights(experience.getJobDescription())
        );
    }

    static List<String> toHighlights(String description) {
        return description.lines()
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .toList();
    }
}
