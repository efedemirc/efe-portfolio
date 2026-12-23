package com.efedemirc.portfolio.project;

import com.efedemirc.portfolio.common.HttpsLink;
import com.efedemirc.portfolio.common.InputText;
import com.efedemirc.portfolio.common.TextItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** What the admin sends to create or replace a project. The position is changed separately. */
public record ProjectRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 5000) String description,
        @NotNull @Size(min = 1, max = 30) List<@TextItem @Size(max = 500) String> technologies,
        @HttpsLink(host = "github.com") @Size(max = 300) String githubUrl
) {
    public ProjectRequest {
        title = InputText.clean(title);
        description = InputText.clean(description);
        technologies = InputText.clean(technologies);
        githubUrl = InputText.clean(githubUrl);
    }
}
