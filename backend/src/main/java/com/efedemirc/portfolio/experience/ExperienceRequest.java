package com.efedemirc.portfolio.experience;

import com.efedemirc.portfolio.common.InputText;
import com.efedemirc.portfolio.common.TextItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

/** What the admin sends to create or replace a job. No end date means it is the current job. */
@ValidPeriod
public record ExperienceRequest(
        @NotBlank @Size(max = 150) String companyName,
        @NotBlank @Size(max = 150) String jobTitle,
        @Size(max = 120) String location,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull @Size(min = 1, max = 30) List<@TextItem @Size(max = 500) String> highlights
) {
    public ExperienceRequest {
        companyName = InputText.clean(companyName);
        jobTitle = InputText.clean(jobTitle);
        location = InputText.clean(location);
        highlights = InputText.clean(highlights);
    }
}
