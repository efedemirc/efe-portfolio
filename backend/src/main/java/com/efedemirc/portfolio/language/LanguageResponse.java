package com.efedemirc.portfolio.language;

/** What the API returns. The list is already sorted, so the sort order itself is not exposed. */
public record LanguageResponse(
        Long id,
        String name,
        String level
) {
    static LanguageResponse from(Language language) {
        return new LanguageResponse(
                language.getId(),
                language.getName(),
                language.getLevel()
        );
    }
}
