package com.efedemirc.portfolio.profile;

import com.efedemirc.portfolio.common.HttpsLink;
import com.efedemirc.portfolio.common.InputText;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** What the admin sends to replace the profile. The limits match the database columns. */
public record ProfileRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Size(max = 200) String headline,
        @NotBlank @Size(max = 5000) String summary,
        @Size(max = 120) String location,
        @Email @Size(max = 200) String email,
        @HttpsLink(host = "github.com") @Size(max = 300) String githubUrl,
        @HttpsLink(host = "linkedin.com") @Size(max = 300) String linkedinUrl
) {
    public ProfileRequest {
        fullName = InputText.clean(fullName);
        headline = InputText.clean(headline);
        summary = InputText.clean(summary);
        location = InputText.clean(location);
        email = InputText.clean(email);
        githubUrl = InputText.clean(githubUrl);
        linkedinUrl = InputText.clean(linkedinUrl);
    }
}
