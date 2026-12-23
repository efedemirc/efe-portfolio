package com.efedemirc.portfolio.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.efedemirc.portfolio.experience.ExperienceRequest;
import com.efedemirc.portfolio.profile.ProfileRequest;
import com.efedemirc.portfolio.project.ProjectRequest;
import com.efedemirc.portfolio.skill.SkillCategoryRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The limits must match the database columns, otherwise the admin gets a server error instead of a message. */
class RequestLimitsTest {

    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();
    private static final String GITHUB = "https://github.com/";
    private static final String LINKEDIN = "https://linkedin.com/";
    private static final LocalDate DAY = LocalDate.of(2026, 1, 1);

    @Test
    void acceptsValuesAtTheLimit() {
        assertThat(wrongFields(profile(0))).isEmpty();
        assertThat(wrongFields(experience(0))).isEmpty();
        assertThat(wrongFields(project(0))).isEmpty();
        assertThat(wrongFields(skills(0))).isEmpty();
    }

    @Test
    void rejectsValuesOneCharacterAboveTheLimit() {
        assertThat(wrongFields(profile(1))).containsExactly(
                "email", "fullName", "githubUrl", "headline", "linkedinUrl", "location", "summary");
        assertThat(wrongFields(experience(1))).containsExactly(
                "companyName", "highlights[0].<list element>", "jobTitle", "location");
        assertThat(wrongFields(project(1))).containsExactly(
                "description", "githubUrl", "technologies[0].<list element>", "title");
        assertThat(wrongFields(skills(1))).containsExactly("name", "skills[0].<list element>");
    }

    @Test
    void rejectsListsWithMoreThanThirtyItems() {
        List<String> items = Collections.nCopies(31, "x");

        assertThat(wrongFields(new SkillCategoryRequest("x", items))).containsExactly("skills");
        assertThat(wrongFields(new ProjectRequest("x", "x", items, null))).containsExactly("technologies");
        assertThat(wrongFields(new ExperienceRequest("x", "x", null, DAY, null, items))).containsExactly("highlights");
    }

    @Test
    void rejectsYearsThatCanOnlyBeTypingMistakes() {
        LocalDate early = LocalDate.of(202, 1, 1);
        LocalDate late = LocalDate.of(20260, 1, 1);

        assertThat(wrongFields(new ExperienceRequest("x", "x", null, early, late, List.of("x"))))
                .containsExactly("endDate", "startDate");
    }

    private static ProfileRequest profile(int extra) {
        String email = "a".repeat(64) + "@" + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(7 + extra);
        return new ProfileRequest(text(120 + extra), text(200 + extra), text(5000 + extra), text(120 + extra), email,
                GITHUB + text(300 - GITHUB.length() + extra), LINKEDIN + text(300 - LINKEDIN.length() + extra));
    }

    private static ExperienceRequest experience(int extra) {
        return new ExperienceRequest(text(150 + extra), text(150 + extra), text(120 + extra), DAY, DAY,
                List.of(text(500 + extra)));
    }

    private static ProjectRequest project(int extra) {
        return new ProjectRequest(text(150 + extra), text(5000 + extra), List.of(text(500 + extra)),
                GITHUB + text(300 - GITHUB.length() + extra));
    }

    private static SkillCategoryRequest skills(int extra) {
        return new SkillCategoryRequest(text(100 + extra), List.of(text(500 + extra)));
    }

    private static String text(int length) {
        return "x".repeat(length);
    }

    private static List<String> wrongFields(Object request) {
        return VALIDATOR.validate(request).stream().map(v -> v.getPropertyPath().toString()).distinct().sorted().toList();
    }
}
