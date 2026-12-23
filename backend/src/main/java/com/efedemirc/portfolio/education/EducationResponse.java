package com.efedemirc.portfolio.education;

import java.time.LocalDate;

/** What the API returns. */
public record EducationResponse(
        Long id,
        String degree,
        String institution,
        String location,
        LocalDate startDate,
        LocalDate endDate
) {
    static EducationResponse from(Education education) {
        return new EducationResponse(
                education.getId(),
                education.getDegree(),
                education.getInstitution(),
                education.getLocation(),
                education.getStartDate(),
                education.getEndDate()
        );
    }
}
